package org.example.springboottext.lostfound;

import org.example.springboottext.lostfound.common.BizException;
import org.example.springboottext.lostfound.common.SessionUserHolder;
import org.example.springboottext.lostfound.entity.ClaimRecord;
import org.example.springboottext.lostfound.entity.LostItem;
import org.example.springboottext.lostfound.entity.SysUser;
import org.example.springboottext.lostfound.mapper.ClaimRecordMapper;
import org.example.springboottext.lostfound.service.ClaimService;
import org.example.springboottext.lostfound.service.ItemService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 认领业务单元测试：覆盖审核权限、重复审核、状态联动、重复申请四类场景。
 */
@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    @Mock
    private ClaimRecordMapper claimMapper;
    @Mock
    private ItemService itemService;

    @InjectMocks
    private ClaimService claimService;

    @BeforeEach
    void setUp() {
        loginAs(3L, "USER");
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    private void loginAs(Long userId, String role) {
        SysUser user = new SysUser();
        user.setId(userId);
        user.setUsername("tester");
        user.setRole(role);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.getSession(true).setAttribute(SessionUserHolder.SESSION_KEY, user);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    /** 一条待审核的认领申请，物品是 1 号用户发布的失物 */
    private ClaimRecord pendingRecord() {
        ClaimRecord record = new ClaimRecord();
        record.setId(100L);
        record.setItemType(1);
        record.setItemId(50L);
        record.setClaimantId(3L);
        record.setStatus(0);
        return record;
    }

    private LostItem itemOwnedBy(Long publisherId) {
        LostItem item = new LostItem();
        item.setId(50L);
        item.setPublisherId(publisherId);
        item.setStatus(0);
        return item;
    }

    // 1. 审核权限：既不是发布人也不是管理员，必须 403
    @Test
    void auditByStrangerThrows403() {
        when(claimMapper.selectById(100L)).thenReturn(pendingRecord());
        when(itemService.getLostInternal(50L)).thenReturn(itemOwnedBy(1L));

        BizException e = assertThrows(BizException.class, () -> claimService.audit(100L, 1));
        assertEquals(403, e.getCode());
        verify(claimMapper, never()).updateAudit(any());
    }

    // 2. 审核权限：发布人本人可以审核（修复前拦截器会先把他拦成 403）
    @Test
    void auditByPublisherAllowed() {
        loginAs(1L, "USER");
        when(claimMapper.selectById(100L)).thenReturn(pendingRecord());
        when(itemService.getLostInternal(50L)).thenReturn(itemOwnedBy(1L));

        claimService.audit(100L, 2);

        verify(claimMapper, times(1)).updateAudit(any());
        // 拒绝时不应该动物品状态
        verify(itemService, never()).markLostClaimed(anyLong());
    }

    // 3. 审核通过：认领记录、物品状态、同物品其他申请三处要一起改（同一事务）
    @Test
    void approveUpdatesRecordItemAndRejectsOthers() {
        loginAs(1L, "ADMIN");
        when(claimMapper.selectById(100L)).thenReturn(pendingRecord());
        // 管理员审核时不需要再查发布人，canOperate 直接短路通过

        claimService.audit(100L, 1);

        verify(claimMapper, times(1)).updateAudit(any());
        verify(itemService, times(1)).markLostClaimed(50L);
        verify(claimMapper, times(1)).updateStatusByItemExcept(eq(1), eq(50L), eq(100L));
    }

    // 4. 重复审核：已经处理过的申请不能再处理
    @Test
    void auditTwiceThrows() {
        ClaimRecord record = pendingRecord();
        record.setStatus(1);
        when(claimMapper.selectById(100L)).thenReturn(record);

        assertThrows(BizException.class, () -> claimService.audit(100L, 1));
        verify(claimMapper, never()).updateAudit(any());
    }

    // 5. 审核结果只能是 1 或 2
    @Test
    void auditRejectsIllegalStatus() {
        assertThrows(BizException.class, () -> claimService.audit(100L, 9));
    }

    // 6. 不能认领自己发布的物品
    @Test
    void cannotClaimOwnItem() {
        when(itemService.getLostInternal(50L)).thenReturn(itemOwnedBy(3L));

        assertThrows(BizException.class,
                () -> claimService.create(1, 50L, "这是我的保温杯", "13800001111"));
        verify(claimMapper, never()).insert(any());
    }

    // 7. 同一物品重复申请会被拦掉
    @Test
    void duplicateClaimRejected() {
        when(itemService.getLostInternal(50L)).thenReturn(itemOwnedBy(1L));
        when(claimMapper.countPending(1, 50L, 3L)).thenReturn(1);

        assertThrows(BizException.class,
                () -> claimService.create(1, 50L, "这是我的保温杯", "13800001111"));
        verify(claimMapper, never()).insert(any());
    }

    // 8. 物品已被认领（状态不是 0）时不能再申请
    @Test
    void cannotClaimAlreadyClaimedItem() {
        LostItem item = itemOwnedBy(1L);
        item.setStatus(1);
        when(itemService.getLostInternal(50L)).thenReturn(item);

        assertThrows(BizException.class,
                () -> claimService.create(1, 50L, "这是我的保温杯", "13800001111"));
    }
}
