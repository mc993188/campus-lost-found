package org.example.springboottext.lostfound.common;

import org.example.springboottext.lostfound.entity.ClaimRecord;
import org.example.springboottext.lostfound.entity.FoundItem;
import org.example.springboottext.lostfound.entity.LostItem;
import org.example.springboottext.lostfound.entity.SysUser;

import java.util.List;

// 显示之前把联系方式打码，不是当事人就看不到了
public final class ViewUtil {
    private ViewUtil() {
    }

    public static LostItem lost(LostItem item, SysUser user) {
        if (item != null && !canSee(item.getPublisherId(), user)) {
            item.setContact(MaskUtil.mask(item.getContact()));
        }
        return item;
    }

    public static FoundItem found(FoundItem item, SysUser user) {
        if (item != null && !canSee(item.getPublisherId(), user)) {
            item.setContact(MaskUtil.mask(item.getContact()));
        }
        return item;
    }

    public static ClaimRecord claim(ClaimRecord record, SysUser user) {
        if (record != null && (user == null || !user.isAdmin()) && !isSelf(record.getClaimantId(), user)) {
            record.setContact(MaskUtil.mask(record.getContact()));
        }
        return record;
    }

    public static void lostList(List<LostItem> list, SysUser user) {
        if (list != null) {
            list.forEach(item -> lost(item, user));
        }
    }

    public static void foundList(List<FoundItem> list, SysUser user) {
        if (list != null) {
            list.forEach(item -> found(item, user));
        }
    }

    public static void claimList(List<ClaimRecord> list, SysUser user) {
        if (list != null) {
            list.forEach(record -> claim(record, user));
        }
    }

    private static boolean canSee(Long ownerId, SysUser user) {
        return user != null && user.isAdmin() || isSelf(ownerId, user);
    }

    private static boolean isSelf(Long id, SysUser user) {
        return user != null && id != null && id.equals(user.getId());
    }
}
