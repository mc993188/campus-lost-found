package org.example.springboottext.lostfound.controller;

import com.alibaba.excel.EasyExcel;
import org.example.springboottext.lostfound.common.BizException;
import org.example.springboottext.lostfound.common.DateTimeUtil;
import org.example.springboottext.lostfound.common.PageResult;
import org.example.springboottext.lostfound.common.SessionUserHolder;
import org.example.springboottext.lostfound.common.ViewUtil;
import org.example.springboottext.lostfound.entity.AuthRequest;
import org.example.springboottext.lostfound.entity.ClaimForm;
import org.example.springboottext.lostfound.entity.ClaimQuery;
import org.example.springboottext.lostfound.entity.FoundItem;
import org.example.springboottext.lostfound.entity.ItemForm;
import org.example.springboottext.lostfound.entity.ItemQuery;
import org.example.springboottext.lostfound.entity.LostItem;
import org.example.springboottext.lostfound.entity.SysUser;
import org.example.springboottext.lostfound.entity.UserInfo;
import org.example.springboottext.lostfound.service.AuthService;
import org.example.springboottext.lostfound.service.ClaimService;
import org.example.springboottext.lostfound.service.ItemService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;
import java.util.UUID;

// 页面跳转都写在这里
@Controller
public class PageController {
    private final AuthService authService;
    private final ItemService itemService;
    private final ClaimService claimService;

    public PageController(AuthService authService, ItemService itemService, ClaimService claimService) {
        this.authService = authService;
        this.itemService = itemService;
        this.claimService = claimService;
    }

    // ================== 通用的文件上传辅助方法 ==================
    private String saveImage(MultipartFile file) {
        if (file != null && !file.isEmpty()) {
            try {
                String originalFilename = file.getOriginalFilename();
                String extension = originalFilename != null && originalFilename.contains(".")
                        ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
                String newFileName = UUID.randomUUID().toString() + extension;

                // 获取当前项目的根目录，并在根目录下创建一个 uploads 文件夹
                String uploadDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator;
                File dir = new File(uploadDir);
                if (!dir.exists()) {
                    boolean created = dir.mkdirs();
                    if (!created) {
                        System.out.println("====== 文件夹创建失败，请检查项目目录是否有写入权限！目标路径：" + uploadDir + " ======");
                        return null;
                    }
                }

                File dest = new File(uploadDir + newFileName);
                file.transferTo(dest);

                System.out.println("====== 图片保存成功！保存路径: " + dest.getAbsolutePath() + " ======");
                return "/uploads/" + newFileName;
            } catch (Exception e) {
                System.out.println("====== 图片保存失败！报错信息如下 ======");
                e.printStackTrace();
            }
        } else {
            System.out.println("====== 本次提交没有包含新图片 ======");
        }
        return null;
    }
    // =================================================================

    @GetMapping({"/", "/index"})
    public String home(Model model) {
        ItemQuery query = new ItemQuery();
        query.setPageNum(1);
        query.setPageSize(3);
        java.util.List<LostItem> lost = itemService.listLost(query).getList();
        java.util.List<FoundItem> found = itemService.listFound(query).getList();
        ViewUtil.lostList(lost, SessionUserHolder.current());
        ViewUtil.foundList(found, SessionUserHolder.current());
        model.addAttribute("lostItems", lost);
        model.addAttribute("foundItems", found);
        return "index";
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String back, Model model) {
        if (SessionUserHolder.current() != null) {
            return "redirect:" + safeBack(back);
        }
        model.addAttribute("auth", new AuthRequest());
        model.addAttribute("back", back);
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute AuthRequest request, @RequestParam(required = false) String back,
                        HttpServletRequest http, RedirectAttributes ra) {
        try {
            UserInfo user = authService.login(request.getUsername(), request.getPassword());
            HttpSession session = http.getSession(true);
            SysUser full = new SysUser();
            full.setId(user.getId());
            full.setUsername(user.getUsername());
            full.setNickname(user.getNickname());
            full.setRole(user.getRole());
            full.setStatus(1);
            session.setAttribute(SessionUserHolder.SESSION_KEY, full);
            ra.addFlashAttribute("notice", "欢迎回来，" + user.getNickname());
            return "redirect:" + safeBack(back);
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/login" + (back != null && !back.isEmpty() ? "?back=" + back : "");
        }
    }

    private String safeBack(String back) {
        if (back != null && back.startsWith("/") && !back.startsWith("//")) {
            return back;
        }
        return "/lost";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("auth", new AuthRequest());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute AuthRequest request, RedirectAttributes ra) {
        try {
            authService.register(request);
            ra.addFlashAttribute("notice", "注册成功，请登录");
            return "redirect:/login";
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request, RedirectAttributes ra) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        ra.addFlashAttribute("notice", "已退出登录");
        return "redirect:/lost";
    }

    // ================== 失物相关页面 ==================
    @GetMapping("/lost")
    public String lostList(@ModelAttribute ItemQuery query, Model model) {
        model.addAttribute("page", itemService.listLost(query));
        model.addAttribute("query", query);
        model.addAttribute("categories", itemService.lostCategories());
        String queryString = query.toQueryString();
        model.addAttribute("pagePrefix", "/lost?" + queryString
                + (queryString.isEmpty() ? "" : "&") + "pageNum=");
        ViewUtil.lostList(modelAttributePageList(model), SessionUserHolder.current());
        return "lost/list";
    }

    @SuppressWarnings("unchecked")
    private java.util.List<LostItem> modelAttributePageList(Model model) {
        return ((org.example.springboottext.lostfound.common.PageResult<LostItem>) model.asMap().get("page")).getList();
    }

    @GetMapping("/lost/new")
    public String lostNew(Model model) {
        model.addAttribute("form", new ItemForm());
        model.addAttribute("action", "/lost");
        model.addAttribute("categories", itemService.lostCategories());
        return "lost/form";
    }

    @PostMapping("/lost")
    public String lostCreate(@ModelAttribute ItemForm form,
                             @RequestParam(value = "imageFile", required = false) MultipartFile file,
                             RedirectAttributes ra) {
        try {
            String imageUrl = saveImage(file);

            LostItem item = new LostItem();
            item.setTitle(form.getTitle());
            item.setCategory(form.getCategory());
            item.setLostPlace(form.getPlace());
            item.setDescription(form.getDescription());
            item.setContact(form.getContact());
            item.setImageUrl(imageUrl != null ? imageUrl : form.getImageUrl());

            itemService.createLost(item, form.getTime());
            ra.addFlashAttribute("notice", "失物信息发布成功");
            return "redirect:/lost";
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/lost/new";
        }
    }

    @GetMapping("/lost/{id}")
    public String lostDetail(@PathVariable Long id, Model model) {
        LostItem item = itemService.getLost(id);
        ViewUtil.lost(item, SessionUserHolder.current());
        model.addAttribute("item", item);
        return "lost/detail";
    }

    @GetMapping("/lost/{id}/edit")
    public String lostEdit(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            LostItem item = itemService.getLost(id);
            if (!SessionUserHolder.canOperate(item.getPublisherId())) {
                ra.addFlashAttribute("error", "只能修改自己发布的信息");
                return "redirect:/lost/" + id;
            }
            ItemForm form = new ItemForm();
            form.setTitle(item.getTitle());
            form.setCategory(item.getCategory());
            form.setPlace(item.getLostPlace());
            form.setTime(DateTimeUtil.formatForInput(item.getLostTime()));
            form.setDescription(item.getDescription());
            form.setContact(item.getContact());
            form.setStatus(item.getStatus());
            form.setImageUrl(item.getImageUrl());

            model.addAttribute("form", form);
            model.addAttribute("action", "/lost/" + id + "/update");
            model.addAttribute("itemId", id);
            model.addAttribute("categories", itemService.lostCategories());
            return "lost/form";
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/lost";
        }
    }

    @PostMapping("/lost/{id}/update")
    public String lostUpdate(@PathVariable Long id,
                             @ModelAttribute ItemForm form,
                             @RequestParam(value = "imageFile", required = false) MultipartFile file,
                             RedirectAttributes ra) {
        try {
            String imageUrl = saveImage(file);
            if (imageUrl != null) {
                form.setImageUrl(imageUrl);
            }

            LostItem item = new LostItem();
            item.setId(id);
            item.setTitle(form.getTitle());
            item.setCategory(form.getCategory());
            item.setLostPlace(form.getPlace());
            item.setDescription(form.getDescription());
            item.setContact(form.getContact());
            item.setStatus(form.getStatus());
            item.setImageUrl(form.getImageUrl());

            itemService.updateLost(item, form.getTime());
            ra.addFlashAttribute("notice", "修改成功");
            return "redirect:/lost/" + id;
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/lost/" + id + "/edit";
        }
    }

    @PostMapping("/lost/{id}/delete")
    public String lostDelete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            itemService.deleteLost(id);
            ra.addFlashAttribute("notice", "已删除");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/lost";
    }

    // ================== 招领相关页面 ==================
    @GetMapping("/found")
    public String foundList(@ModelAttribute ItemQuery query, Model model) {
        model.addAttribute("page", itemService.listFound(query));
        model.addAttribute("query", query);
        model.addAttribute("categories", itemService.foundCategories());
        String queryString = query.toQueryString();
        model.addAttribute("pagePrefix", "/found?" + queryString
                + (queryString.isEmpty() ? "" : "&") + "pageNum=");
        ViewUtil.foundList(modelAttributeFoundList(model), SessionUserHolder.current());
        return "found/list";
    }

    @SuppressWarnings("unchecked")
    private java.util.List<FoundItem> modelAttributeFoundList(Model model) {
        return ((org.example.springboottext.lostfound.common.PageResult<FoundItem>) model.asMap().get("page")).getList();
    }

    @GetMapping("/found/new")
    public String foundNew(Model model) {
        model.addAttribute("form", new ItemForm());
        model.addAttribute("action", "/found");
        model.addAttribute("categories", itemService.foundCategories());
        return "found/form";
    }

    @PostMapping("/found")
    public String foundCreate(@ModelAttribute ItemForm form,
                              @RequestParam(value = "imageFile", required = false) MultipartFile file,
                              RedirectAttributes ra) {
        try {
            String imageUrl = saveImage(file);

            FoundItem item = new FoundItem();
            item.setTitle(form.getTitle());
            item.setCategory(form.getCategory());
            item.setFoundPlace(form.getPlace());
            item.setDescription(form.getDescription());
            item.setContact(form.getContact());
            item.setImageUrl(imageUrl != null ? imageUrl : form.getImageUrl());

            itemService.createFound(item, form.getTime());
            ra.addFlashAttribute("notice", "招领信息发布成功");
            return "redirect:/found";
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/found/new";
        }
    }

    @GetMapping("/found/{id}")
    public String foundDetail(@PathVariable Long id, Model model) {
        FoundItem item = itemService.getFound(id);
        ViewUtil.found(item, SessionUserHolder.current());
        model.addAttribute("item", item);
        return "found/detail";
    }

    @GetMapping("/found/{id}/edit")
    public String foundEdit(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            FoundItem item = itemService.getFound(id);
            if (!SessionUserHolder.canOperate(item.getPublisherId())) {
                ra.addFlashAttribute("error", "只能修改自己发布的信息");
                return "redirect:/found/" + id;
            }
            ItemForm form = new ItemForm();
            form.setTitle(item.getTitle());
            form.setCategory(item.getCategory());
            form.setPlace(item.getFoundPlace());
            form.setTime(DateTimeUtil.formatForInput(item.getFoundTime()));
            form.setDescription(item.getDescription());
            form.setContact(item.getContact());
            form.setStatus(item.getStatus());
            form.setImageUrl(item.getImageUrl());

            model.addAttribute("form", form);
            model.addAttribute("action", "/found/" + id + "/update");
            model.addAttribute("itemId", id);
            model.addAttribute("categories", itemService.foundCategories());
            return "found/form";
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/found";
        }
    }

    @PostMapping("/found/{id}/update")
    public String foundUpdate(@PathVariable Long id,
                              @ModelAttribute ItemForm form,
                              @RequestParam(value = "imageFile", required = false) MultipartFile file,
                              RedirectAttributes ra) {
        try {
            String imageUrl = saveImage(file);
            if (imageUrl != null) {
                form.setImageUrl(imageUrl);
            }

            FoundItem item = new FoundItem();
            item.setId(id);
            item.setTitle(form.getTitle());
            item.setCategory(form.getCategory());
            item.setFoundPlace(form.getPlace());
            item.setDescription(form.getDescription());
            item.setContact(form.getContact());
            item.setStatus(form.getStatus());
            item.setImageUrl(form.getImageUrl());

            itemService.updateFound(item, form.getTime());
            ra.addFlashAttribute("notice", "修改成功");
            return "redirect:/found/" + id;
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/found/" + id + "/edit";
        }
    }

    @PostMapping("/found/{id}/delete")
    public String foundDelete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            itemService.deleteFound(id);
            ra.addFlashAttribute("notice", "已删除");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/found";
    }

    // ================== 认领相关页面 ==================
    @GetMapping("/claims")
    public String claimList(@ModelAttribute ClaimQuery query, Model model) {
        model.addAttribute("page", claimService.list(query));
        model.addAttribute("query", query);
        String queryString = query.toQueryString();
        model.addAttribute("pagePrefix", "/claims?" + queryString
                + (queryString.isEmpty() ? "" : "&") + "pageNum=");
        return "claims/list";
    }

    @GetMapping("/claims/{id}")
    public String claimDetail(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("record", ViewUtil.claim(claimService.get(id), SessionUserHolder.current()));
            return "claims/detail";
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/claims";
        }
    }

    @PostMapping("/claims")
    public String claimCreate(@ModelAttribute ClaimForm form, @RequestParam(required = false) String backUrl,
                              RedirectAttributes ra) {
        try {
            claimService.create(form.getItemType(), form.getItemId(), form.getClaimDesc(), form.getContact());
            ra.addFlashAttribute("notice", "认领申请已提交，请等待发布人审核");
            return "redirect:" + (backUrl == null || backUrl.isEmpty() ? "/claims" : backUrl);
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:" + (backUrl == null || backUrl.isEmpty() ? "/claims" : backUrl);
        }
    }

    @PostMapping("/claims/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes ra) {
        return audit(id, 1, ra);
    }

    @PostMapping("/claims/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes ra) {
        return audit(id, 2, ra);
    }

    private String audit(Long id, Integer status, RedirectAttributes ra) {
        try {
            claimService.audit(id, status);
            ra.addFlashAttribute("notice", status == 1 ? "已通过认领申请" : "已拒绝认领申请");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/claims";
    }

    @PostMapping("/claims/{id}/delete")
    public String claimDelete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            claimService.delete(id);
            ra.addFlashAttribute("notice", "认领申请已删除");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/claims";
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        SysUser user = SessionUserHolder.require();
        model.addAttribute("user", UserInfo.from(user));
        return "profile";
    }

    // ================== 兼容前端 /lost/export 的导出接口 ==================
    @GetMapping("/lost/export")
    public void exportLostCompat(HttpServletResponse response) throws IOException {
        // 1. 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("失物信息列表", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        // 2. 获取数据 (这里用你们现成的方法)
        ItemQuery query = new ItemQuery();
        query.setPageSize(10000);
        // 注意这里调用的 service 名字，你要和 ApiController 里写的一样
        PageResult<LostItem> page = itemService.listLost(query);
        List<LostItem> list = page.getList();

        // 3. 写出 Excel
        EasyExcel.write(response.getOutputStream(), LostItem.class)
                .sheet("失物信息")
                .doWrite(list);
    }
    // ======================================================================
}