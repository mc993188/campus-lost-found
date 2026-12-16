package org.example.springboottext.lostfound;

import com.github.pagehelper.PageHelper;
import org.example.springboottext.lostfound.common.BizException;
import org.example.springboottext.lostfound.common.PageResult;
import org.example.springboottext.lostfound.common.SessionUserHolder;
import org.example.springboottext.lostfound.entity.FoundItem;
import org.example.springboottext.lostfound.entity.ItemFilter;
import org.example.springboottext.lostfound.entity.ItemQuery;
import org.example.springboottext.lostfound.entity.LostItem;
import org.example.springboottext.lostfound.entity.SysUser;
import org.example.springboottext.lostfound.mapper.FoundItemMapper;
import org.example.springboottext.lostfound.mapper.LostItemMapper;
import org.example.springboottext.lostfound.mapper.SysUserMapper;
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

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 核心业务 Service 单元测试：覆盖分页、导出、校验、越权四类场景。
 * 用 Mockito 打桩 Mapper，不依赖数据库，可以随时跑。
 */
@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private LostItemMapper lostMapper;
    @Mock
    private FoundItemMapper foundMapper;
    @Mock
    private SysUserMapper userMapper;

    @InjectMocks
    private ItemService itemService;

    @BeforeEach
    void setUp() {
        loginAs(2L, "USER");
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
        PageHelper.clearPage();
    }

    /** 模拟一次已登录请求，让 SessionUserHolder 能取到当前用户 */
    private void loginAs(Long userId, String role) {
        SysUser user = new SysUser();
        user.setId(userId);
        user.setUsername("tester");
        user.setRole(role);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.getSession(true).setAttribute(SessionUserHolder.SESSION_KEY, user);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    private List<LostItem> lostItems(int count) {
        List<LostItem> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            LostItem item = new LostItem();
            item.setId((long) i);
            item.setTitle("失物" + i);
            list.add(item);
        }
        return list;
    }

    // 1. 分页查询：非法分页参数会被纠正，且执行完必须清掉 PageHelper 的 ThreadLocal
    @Test
    void listLostNormalizesParamsAndClearsPage() {
        when(lostMapper.selectByQuery(any())).thenReturn(lostItems(3));

        ItemQuery query = new ItemQuery();
        query.setPageNum(0);
        query.setPageSize(999);
        PageResult<LostItem> page = itemService.listLost(query);

        assertEquals(1, query.getPageNum());
        assertEquals(8, query.getPageSize());
        assertEquals(3, page.getList().size());
        // 关键：无论成功还是抛异常，finally 里都要 clearPage，否则会污染同线程的下一条 SQL
        assertNull(PageHelper.getLocalPage(), "分页结束后 ThreadLocal 必须被清理");
    }

    // 2. 导出：走不分页的 Mapper 方法，一次取回全部命中记录（修复前只能导 8 条）
    @Test
    void exportLostTakesAllMatchedRowsWithoutPaging() {
        when(lostMapper.selectAllForExport(any())).thenReturn(lostItems(14));

        ItemQuery query = new ItemQuery();
        query.setPageSize(10000); // 即使调用方还想用"把 pageSize 调大"的老办法，也不会再被截断
        List<LostItem> list = itemService.listLostForExport(query);

        assertEquals(14, list.size());
        verify(lostMapper, times(1)).selectAllForExport(any());
        verify(lostMapper, never()).selectByQuery(any());
    }

    // 3. 导出：筛选条件原样传给 Mapper，保证"看到什么导出什么"
    @Test
    void exportLostKeepsFilterConditions() {
        when(lostMapper.selectAllForExport(any())).thenReturn(lostItems(2));

        ItemQuery query = new ItemQuery();
        query.setKeyword("  保温杯 ");
        query.setCategory("生活用品");
        query.setStatus(0);
        itemService.listLostForExport(query);

        verify(lostMapper).selectAllForExport(org.mockito.ArgumentMatchers.argThat(q ->
                "保温杯".equals(q.getKeyword())
                        && "生活用品".equals(q.getCategory())
                        && Integer.valueOf(0).equals(q.getStatus())));
    }

    // 3.1 回归保护：导出参数对象绝不能带分页字段。
    // 配置里 support-methods-arguments=true，PageHelper 会从参数对象自动读 pageNum/pageSize 加 LIMIT，
    // 一旦有人往 ItemFilter 上加了分页字段，导出又会退化成只导一页。
    @Test
    void exportFilterMustNotCarryPagingFields() {
        assertThrows(NoSuchFieldException.class, () -> ItemFilter.class.getDeclaredField("pageNum"));
        assertThrows(NoSuchFieldException.class, () -> ItemFilter.class.getDeclaredField("pageSize"));
    }

    // 4. 详情：查不到就抛 404，不返回 null 让上层去猜
    @Test
    void getLostThrows404WhenMissing() {
        when(lostMapper.selectById(99L)).thenReturn(null);
        BizException e = assertThrows(BizException.class, () -> itemService.getLost(99L));
        assertEquals(404, e.getCode());
    }

    // 5. 新增：必填项为空直接拦掉，不会走到数据库
    @Test
    void createLostRejectsBlankTitle() {
        LostItem item = new LostItem();
        item.setTitle("  ");
        item.setCategory("生活用品");
        item.setLostPlace("图书馆");
        item.setContact("13800001111");
        assertThrows(BizException.class, () -> itemService.createLost(item, "2026-11-20 14:30"));
        verify(lostMapper, never()).insert(any());
    }

    // 6. 新增：发布人取当前登录用户，状态和逻辑删除标记由服务端兜底
    @Test
    void createLostFillsPublisherAndDefaults() {
        LostItem item = new LostItem();
        item.setTitle("保温杯");
        item.setCategory("生活用品");
        item.setLostPlace("图书馆");
        item.setContact("13800001111");
        item.setStatus(2); // 前端就算传了状态，也会被服务端覆盖成待认领

        LostItem saved = itemService.createLost(item, "2026-11-20 14:30");

        assertEquals(2L, saved.getPublisherId());
        assertEquals(0, saved.getStatus());
        assertEquals(0, saved.getDeleted());
        verify(lostMapper, times(1)).insert(item);
    }

    // 7. 越权：不是发布人也不是管理员，修改别人的失物必须 403
    @Test
    void updateOthersLostItemThrows403() {
        LostItem old = new LostItem();
        old.setId(10L);
        old.setPublisherId(1L); // 别人发的
        when(lostMapper.selectById(10L)).thenReturn(old);

        LostItem form = new LostItem();
        form.setId(10L);
        form.setTitle("改标题");
        form.setCategory("生活用品");
        form.setLostPlace("图书馆");
        form.setContact("13800001111");

        BizException e = assertThrows(BizException.class,
                () -> itemService.updateLost(form, "2026-11-20 14:30"));
        assertEquals(403, e.getCode());
        verify(lostMapper, never()).update(any());
    }

    // 8. 越权：管理员可以操作任何人的信息
    @Test
    void adminCanUpdateOthersLostItem() {
        loginAs(1L, "ADMIN");
        LostItem old = new LostItem();
        old.setId(10L);
        old.setPublisherId(2L);
        when(lostMapper.selectById(10L)).thenReturn(old);

        LostItem form = new LostItem();
        form.setId(10L);
        form.setTitle("改标题");
        form.setCategory("生活用品");
        form.setLostPlace("图书馆");
        form.setContact("13800001111");

        itemService.updateLost(form, "2026-11-20 14:30");
        verify(lostMapper, times(1)).update(old);
    }

    // 9. 招领导出与失物走同一套逻辑
    @Test
    void exportFoundTakesAllMatchedRows() {
        List<FoundItem> found = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            FoundItem item = new FoundItem();
            item.setId((long) i);
            found.add(item);
        }
        when(foundMapper.selectAllForExport(any())).thenReturn(found);

        assertEquals(9, itemService.listFoundForExport(new ItemQuery()).size());
        verify(foundMapper, never()).selectByQuery(any());
    }
}
