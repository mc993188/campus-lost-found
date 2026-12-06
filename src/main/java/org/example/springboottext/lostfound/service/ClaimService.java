package org.example.springboottext.lostfound.service;

import com.github.pagehelper.PageHelper;
import org.example.springboottext.lostfound.common.BizException;
import org.example.springboottext.lostfound.common.PageResult;
import org.example.springboottext.lostfound.common.SessionUserHolder;
import org.example.springboottext.lostfound.entity.ClaimQuery;
import org.example.springboottext.lostfound.entity.ClaimRecord;
import org.example.springboottext.lostfound.entity.FoundItem;
import org.example.springboottext.lostfound.entity.LostItem;
import org.example.springboottext.lostfound.entity.SysUser;
import org.example.springboottext.lostfound.mapper.ClaimRecordMapper;
import lombok.extern.slf4j.Slf4j; // 必须要有这个
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j // 加上日志注解
@Service
public class ClaimService {
    private final ClaimRecordMapper claimMapper;
    private final ItemService itemService;

    public ClaimService(ClaimRecordMapper claimMapper, ItemService itemService) {
        this.claimMapper = claimMapper;
        this.itemService = itemService;
    }

    public PageResult<ClaimRecord> list(ClaimQuery query) {
        query.normalize();
        SysUser user = SessionUserHolder.require();
        if (!user.isAdmin()) {
            query.setOnlyMine(true);
            query.setCurrentUserId(user.getId());
        }
        PageHelper.startPage(query.getPageNum(), query.getPageSize());
        try {
            return PageResult.of(claimMapper.selectByQuery(query), query.getPageNum(), query.getPageSize());
        } finally {
            PageHelper.clearPage();
        }
    }

    public ClaimRecord get(Long id) {
        ClaimRecord record = claimMapper.selectById(id);
        if (record == null) {
            throw new BizException(404, "认领记录不存在");
        }
        SysUser user = SessionUserHolder.require();
        boolean related = user.isAdmin()
                || user.getId().equals(record.getClaimantId())
                || user.getId().equals(itemPublisherId(record));
        if (!related) {
            throw new BizException(403, "无权查看该认领记录");
        }
        return record;
    }

    @Transactional(rollbackFor = Exception.class)
    public ClaimRecord create(Integer itemType, Long itemId, String claimDesc, String contact) {
        SysUser user = SessionUserHolder.require();
        if (itemType == null || (itemType != 1 && itemType != 2)) {
            throw new BizException("物品类型不合法");
        }
        if (itemId == null || itemId <= 0) {
            throw new BizException("物品ID不合法");
        }
        if (claimDesc == null || claimDesc.trim().isEmpty() || claimDesc.length() > 500) {
            throw new BizException("请填写认领说明且不超过 500 字");
        }
        if (contact == null || contact.trim().isEmpty() || contact.length() > 50) {
            throw new BizException("请填写联系方式且不超过 50 字");
        }

        Long publisherId;
        if (itemType == 1) {
            LostItem item = itemService.getLostInternal(itemId);
            if (item == null || item.getStatus() != 0) {
                throw new BizException("该失物不可认领");
            }
            publisherId = item.getPublisherId();
        } else {
            FoundItem item = itemService.getFoundInternal(itemId);
            if (item == null || item.getStatus() != 0) {
                throw new BizException("该招领物品不可认领");
            }
            publisherId = item.getPublisherId();
        }
        if (publisherId.equals(user.getId())) {
            throw new BizException("不能认领自己发布的物品");
        }
        if (claimMapper.countPending(itemType, itemId, user.getId()) > 0) {
            throw new BizException("您已提交申请，请等待发布人审核");
        }

        ClaimRecord record = new ClaimRecord();
        record.setItemType(itemType);
        record.setItemId(itemId);
        record.setClaimantId(user.getId());
        record.setClaimDesc(claimDesc);
        record.setContact(contact);
        record.setStatus(0);
        claimMapper.insert(record);

        log.info("【业务日志】用户 {} 提交了认领申请，物品类型：{}，物品ID：{}", user.getUsername(), itemType, itemId);

        return record;
    }

    @Transactional(rollbackFor = Exception.class)
    public void audit(Long id, Integer status) {
        if (status == null || (status != 1 && status != 2)) {
            throw new BizException("审核结果只能是 1-通过 或 2-拒绝");
        }
        ClaimRecord record = claimMapper.selectById(id);
        if (record == null) {
            throw new BizException(404, "认领记录不存在");
        }
        if (record.getStatus() != 0) {
            throw new BizException("该申请已审核，不能重复处理");
        }
        SysUser user = SessionUserHolder.require();
        boolean canAudit = user.isAdmin() || user.getId().equals(itemPublisherId(record));
        if (!canAudit) {
            throw new BizException(403, "只有发布人或管理员可以审核");
        }

        log.info("【业务日志】操作人 {} 开始审核认领记录 ID: {}，审核结果: {}", user.getUsername(), id, status == 1 ? "通过" : "拒绝");

        record.setStatus(status);
        record.setAuditUserId(user.getId());
        record.setAuditTime(LocalDateTime.now());
        claimMapper.updateAudit(record);

        if (status == 1) {
            if (record.getItemType() == 1) {
                itemService.markLostClaimed(record.getItemId());
            } else {
                itemService.markFoundClaimed(record.getItemId());
            }
            claimMapper.updateStatusByItemExcept(record.getItemType(), record.getItemId(), id);
        }
    }

    public void delete(Long id) {
        ClaimRecord record = claimMapper.selectById(id);
        if (record == null) {
            throw new BizException(404, "认领记录不存在");
        }
        SysUser user = SessionUserHolder.require();
        if (!user.isAdmin() && !user.getId().equals(record.getClaimantId())) {
            throw new BizException(403, "只能删除自己提交的申请");
        }
        claimMapper.deleteById(id);
    }

    private Long itemPublisherId(ClaimRecord record) {
        if (record.getItemType() != null && record.getItemType() == 1) {
            LostItem item = itemService.getLostInternal(record.getItemId());
            return item == null ? null : item.getPublisherId();
        }
        FoundItem item = itemService.getFoundInternal(record.getItemId());
        return item == null ? null : item.getPublisherId();
    }
}