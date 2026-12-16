package org.example.springboottext.lostfound.controller;

import org.example.springboottext.lostfound.common.ExcelExportUtil;
import org.example.springboottext.lostfound.common.PageResult;
import org.example.springboottext.lostfound.common.Result;
import org.example.springboottext.lostfound.common.SessionUserHolder;
import org.example.springboottext.lostfound.common.ViewUtil;
import org.example.springboottext.lostfound.entity.AuthRequest;
import org.example.springboottext.lostfound.entity.ClaimForm;
import org.example.springboottext.lostfound.entity.ClaimQuery;
import org.example.springboottext.lostfound.entity.ClaimRecord;
import org.example.springboottext.lostfound.entity.FoundItem;
import org.example.springboottext.lostfound.entity.ItemForm;
import org.example.springboottext.lostfound.entity.ItemQuery;
import org.example.springboottext.lostfound.entity.LostItem;
import org.example.springboottext.lostfound.entity.SysUser;
import org.example.springboottext.lostfound.entity.UserInfo;
import org.example.springboottext.lostfound.service.AuthService;
import org.example.springboottext.lostfound.service.ClaimService;
import org.example.springboottext.lostfound.service.ItemService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

// 所有 /api 开头的接口都写在这
@RestController
@RequestMapping("/api")
public class ApiController {
    private final AuthService authService;
    private final ItemService itemService;
    private final ClaimService claimService;

    public ApiController(AuthService authService, ItemService itemService, ClaimService claimService) {
        this.authService = authService;
        this.itemService = itemService;
        this.claimService = claimService;
    }

    // 登录注册
    @PostMapping("/auth/login")
    public Result<UserInfo> login(@RequestBody AuthRequest request, HttpServletRequest http) {
        UserInfo user = authService.login(request.getUsername(), request.getPassword());
        HttpSession session = http.getSession(true);
        SysUser full = new SysUser();
        full.setId(user.getId());
        full.setUsername(user.getUsername());
        full.setNickname(user.getNickname());
        full.setRole(user.getRole());
        full.setStatus(1);
        session.setAttribute(SessionUserHolder.SESSION_KEY, full);
        session.setAttribute(SessionUserHolder.CSRF_KEY, UUID.randomUUID().toString());
        return Result.ok(user);
    }

    @PostMapping("/auth/register")
    public Result<UserInfo> register(@RequestBody AuthRequest request) {
        return Result.ok(authService.register(request));
    }

    @PostMapping("/auth/logout")
    public Result<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return Result.ok();
    }

    @GetMapping("/users/me")
    public Result<UserInfo> me() {
        SysUser user = SessionUserHolder.require();
        return Result.ok(UserInfo.from(user));
    }

    // 失物的增删改查
    @GetMapping("/lost")
    public Result<PageResult<LostItem>> lostList(@ModelAttribute ItemQuery query) {
        PageResult<LostItem> page = itemService.listLost(query);
        ViewUtil.lostList(page.getList(), SessionUserHolder.current());
        return Result.ok(page);
    }

    @GetMapping("/lost/{id}")
    public Result<LostItem> lostDetail(@PathVariable Long id) {
        return Result.ok(ViewUtil.lost(itemService.getLost(id), SessionUserHolder.current()));
    }

    @PostMapping("/lost")
    public Result<LostItem> lostCreate(@RequestBody ItemForm form) {
        LostItem item = new LostItem();
        item.setTitle(form.getTitle());
        item.setCategory(form.getCategory());
        item.setLostPlace(form.getPlace());
        item.setDescription(form.getDescription());
        item.setContact(form.getContact());
        item.setStatus(form.getStatus());
        return Result.ok(itemService.createLost(item, form.getTime()));
    }

    @PutMapping("/lost/{id}")
    public Result<LostItem> lostUpdate(@PathVariable Long id, @RequestBody ItemForm form) {
        LostItem item = new LostItem();
        item.setId(id);
        item.setTitle(form.getTitle());
        item.setCategory(form.getCategory());
        item.setLostPlace(form.getPlace());
        item.setDescription(form.getDescription());
        item.setContact(form.getContact());
        item.setStatus(form.getStatus());
        return Result.ok(itemService.updateLost(item, form.getTime()));
    }

    @DeleteMapping("/lost/{id}")
    public Result<Void> lostDelete(@PathVariable Long id) {
        itemService.deleteLost(id);
        return Result.ok();
    }

    // 招领的增删改查
    @GetMapping("/found")
    public Result<PageResult<FoundItem>> foundList(@ModelAttribute ItemQuery query) {
        PageResult<FoundItem> page = itemService.listFound(query);
        ViewUtil.foundList(page.getList(), SessionUserHolder.current());
        return Result.ok(page);
    }

    @GetMapping("/found/{id}")
    public Result<FoundItem> foundDetail(@PathVariable Long id) {
        return Result.ok(ViewUtil.found(itemService.getFound(id), SessionUserHolder.current()));
    }

    @PostMapping("/found")
    public Result<FoundItem> foundCreate(@RequestBody ItemForm form) {
        FoundItem item = new FoundItem();
        item.setTitle(form.getTitle());
        item.setCategory(form.getCategory());
        item.setFoundPlace(form.getPlace());
        item.setDescription(form.getDescription());
        item.setContact(form.getContact());
        item.setStatus(form.getStatus());
        return Result.ok(itemService.createFound(item, form.getTime()));
    }

    @PutMapping("/found/{id}")
    public Result<FoundItem> foundUpdate(@PathVariable Long id, @RequestBody ItemForm form) {
        FoundItem item = new FoundItem();
        item.setId(id);
        item.setTitle(form.getTitle());
        item.setCategory(form.getCategory());
        item.setFoundPlace(form.getPlace());
        item.setDescription(form.getDescription());
        item.setContact(form.getContact());
        item.setStatus(form.getStatus());
        return Result.ok(itemService.updateFound(item, form.getTime()));
    }

    @DeleteMapping("/found/{id}")
    public Result<Void> foundDelete(@PathVariable Long id) {
        itemService.deleteFound(id);
        return Result.ok();
    }

    // 认领申请和审核
    @GetMapping("/claims")
    public Result<PageResult<ClaimRecord>> claimList(@ModelAttribute ClaimQuery query) {
        PageResult<ClaimRecord> page = claimService.list(query);
        ViewUtil.claimList(page.getList(), SessionUserHolder.current());
        return Result.ok(page);
    }

    @GetMapping("/claims/{id}")
    public Result<ClaimRecord> claimDetail(@PathVariable Long id) {
        return Result.ok(ViewUtil.claim(claimService.get(id), SessionUserHolder.current()));
    }

    @PostMapping("/claims")
    public Result<ClaimRecord> claimCreate(@RequestBody ClaimForm form) {
        return Result.ok(claimService.create(form.getItemType(), form.getItemId(),
                form.getClaimDesc(), form.getContact()));
    }

    @PostMapping("/claims/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        claimService.audit(id, 1);
        return Result.ok();
    }

    @PostMapping("/claims/{id}/reject")
    public Result<Void> reject(@PathVariable Long id) {
        claimService.audit(id, 2);
        return Result.ok();
    }

    @DeleteMapping("/claims/{id}")
    public Result<Void> claimDelete(@PathVariable Long id) {
        claimService.delete(id);
        return Result.ok();
    }
    // ================== 导出 Excel ==================

    // 导出失物：筛选条件与列表页保持一致，看到什么就导出什么
    @GetMapping("/lost/export")
    public void exportLost(@ModelAttribute ItemQuery query, HttpServletResponse response) throws IOException {
        List<LostItem> list = itemService.listLostForExport(query);
        ExcelExportUtil.write(response, "失物信息列表", "失物信息", LostItem.class, list);
    }

    // 导出招领：与失物导出同一套逻辑
    @GetMapping("/found/export")
    public void exportFound(@ModelAttribute ItemQuery query, HttpServletResponse response) throws IOException {
        List<FoundItem> list = itemService.listFoundForExport(query);
        ExcelExportUtil.write(response, "招领信息列表", "招领信息", FoundItem.class, list);
    }
}
