package org.example.springboottext.lostfound.service;

import com.github.pagehelper.PageHelper;
import org.example.springboottext.lostfound.common.BizException;
import org.example.springboottext.lostfound.common.DateTimeUtil;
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
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

// 失物和招领的业务逻辑，查询、增删改都在这里
@Service
public class ItemService {
    private final LostItemMapper lostMapper;
    private final FoundItemMapper foundMapper;
    private final SysUserMapper userMapper;

    public ItemService(LostItemMapper lostMapper, FoundItemMapper foundMapper, SysUserMapper userMapper) {
        this.lostMapper = lostMapper;
        this.foundMapper = foundMapper;
        this.userMapper = userMapper;
    }

    // 失物
    public PageResult<LostItem> listLost(ItemQuery query) {
        query.normalize();
        PageHelper.startPage(query.getPageNum(), query.getPageSize());
        try {
            return PageResult.of(lostMapper.selectByQuery(query), query.getPageNum(), query.getPageSize());
        } finally {
            // 异常时也要清理 ThreadLocal，避免分页参数污染同一线程上的下一条SQL
            PageHelper.clearPage();
        }
    }

    // 导出用：筛选条件与列表完全一致，但不分页，一次取回全部命中记录。
    // 注意不能把 ItemQuery 直接传给 Mapper——support-methods-arguments=true 时
    // PageHelper 会从参数对象里自动读 pageNum/pageSize 加 LIMIT，导出就只剩一页。
    public List<LostItem> listLostForExport(ItemQuery query) {
        query.normalize();
        return lostMapper.selectAllForExport(ItemFilter.from(query));
    }

    public LostItem getLost(Long id) {
        LostItem item = lostMapper.selectById(id);
        if (item == null) {
            throw new BizException(404, "失物信息不存在或已删除");
        }
        return item;
    }

    public LostItem createLost(LostItem item, String timeText) {
        validate(item.getTitle(), item.getCategory(), item.getLostPlace(), item.getContact(), item.getDescription());
        item.setLostTime(DateTimeUtil.parse(timeText));
        item.setStatus(0);
        item.setDeleted(0);
        item.setPublisherId(SessionUserHolder.require().getId());
        lostMapper.insert(item);
        return item;
    }

    public LostItem updateLost(LostItem form, String timeText) {
        LostItem old = getLost(form.getId());
        checkOwner(old.getPublisherId());
        validate(form.getTitle(), form.getCategory(), form.getLostPlace(), form.getContact(), form.getDescription());
        old.setTitle(form.getTitle());
        old.setCategory(form.getCategory());
        old.setLostPlace(form.getLostPlace());
        old.setLostTime(DateTimeUtil.parse(timeText));
        old.setDescription(form.getDescription());
        old.setContact(form.getContact());

        //补上这一行：将新的图片路径同步给旧对象
        if (form.getImageUrl() != null) {
            old.setImageUrl(form.getImageUrl());
        }

        if (form.getStatus() != null && form.getStatus() >= 0 && form.getStatus() <= 2) {
            old.setStatus(form.getStatus());
        }
        lostMapper.update(old);
        return old;
    }

    public void deleteLost(Long id) {
        LostItem item = getLost(id);
        checkOwner(item.getPublisherId());
        lostMapper.logicalDelete(id);
    }

    public void closeLost(Long id) {
        LostItem item = getLost(id);
        checkOwner(item.getPublisherId());
        lostMapper.updateStatus(id, 2);
    }

    public List<String> lostCategories() {
        return lostMapper.selectCategories();
    }

    // 招领
    public PageResult<FoundItem> listFound(ItemQuery query) {
        query.normalize();
        PageHelper.startPage(query.getPageNum(), query.getPageSize());
        try {
            return PageResult.of(foundMapper.selectByQuery(query), query.getPageNum(), query.getPageSize());
        } finally {
            PageHelper.clearPage();
        }
    }

    // 导出用：筛选条件与列表完全一致，但不分页，一次取回全部命中记录
    public List<FoundItem> listFoundForExport(ItemQuery query) {
        query.normalize();
        return foundMapper.selectAllForExport(ItemFilter.from(query));
    }

    public FoundItem getFound(Long id) {
        FoundItem item = foundMapper.selectById(id);
        if (item == null) {
            throw new BizException(404, "招领信息不存在或已删除");
        }
        return item;
    }

    public FoundItem createFound(FoundItem item, String timeText) {
        validate(item.getTitle(), item.getCategory(), item.getFoundPlace(), item.getContact(), item.getDescription());
        item.setFoundTime(DateTimeUtil.parse(timeText));
        item.setStatus(0);
        item.setDeleted(0);
        item.setPublisherId(SessionUserHolder.require().getId());
        foundMapper.insert(item);
        return item;
    }

    public FoundItem updateFound(FoundItem form, String timeText) {
        FoundItem old = getFound(form.getId());
        checkOwner(old.getPublisherId());
        validate(form.getTitle(), form.getCategory(), form.getFoundPlace(), form.getContact(), form.getDescription());
        old.setTitle(form.getTitle());
        old.setCategory(form.getCategory());
        old.setFoundPlace(form.getFoundPlace());
        old.setFoundTime(DateTimeUtil.parse(timeText));
        old.setDescription(form.getDescription());
        old.setContact(form.getContact());

        //将新的图片路径同步给旧对象
        if (form.getImageUrl() != null) {
            old.setImageUrl(form.getImageUrl());
        }

        if (form.getStatus() != null && form.getStatus() >= 0 && form.getStatus() <= 2) {
            old.setStatus(form.getStatus());
        }
        foundMapper.update(old);
        return old;
    }

    public void deleteFound(Long id) {
        FoundItem item = getFound(id);
        checkOwner(item.getPublisherId());
        foundMapper.logicalDelete(id);
    }

    public void closeFound(Long id) {
        FoundItem item = getFound(id);
        checkOwner(item.getPublisherId());
        foundMapper.updateStatus(id, 2);
    }

    public List<String> foundCategories() {
        return foundMapper.selectCategories();
    }

    // 内部用的方法
    private void checkOwner(Long publisherId) {
        if (!SessionUserHolder.canOperate(publisherId)) {
            throw new BizException(403, "只能操作自己发布的信息");
        }
    }

    private void validate(String title, String category, String place, String contact, String description) {
        if (title == null || title.trim().isEmpty() || title.length() > 100) {
            throw new BizException("物品名称不能为空且不超过 100 字");
        }
        if (category == null || category.trim().isEmpty() || category.length() > 50) {
            throw new BizException("物品分类不能为空且不超过 50 字");
        }
        if (place == null || place.trim().isEmpty() || place.length() > 100) {
            throw new BizException("地点不能为空且不超过 100 字");
        }
        if (contact == null || contact.trim().isEmpty() || contact.length() > 50) {
            throw new BizException("联系方式不能为空且不超过 50 字");
        }
        if (description != null && description.length() > 500) {
            throw new BizException("详细描述不能超过 500 字");
        }
    }

    //认领业务里要用到，判断物品状态和是谁发的
    public LostItem getLostInternal(Long id) {
        return lostMapper.selectById(id);
    }

    public FoundItem getFoundInternal(Long id) {
        return foundMapper.selectById(id);
    }

    public SysUser getUser(Long id) {
        return userMapper.findById(id);
    }

    public void markLostClaimed(Long id) {
        lostMapper.updateStatus(id, 1);
    }

    public void markFoundClaimed(Long id) {
        foundMapper.updateStatus(id, 1);
    }

    public LocalDateTime now() {
        return LocalDateTime.now();
    }
}