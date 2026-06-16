package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.community.domain.CeCommunityPost;
import com.campuseats.business.community.domain.CePostComment;
import com.campuseats.business.community.service.PostCommentService;
import com.campuseats.business.community.service.PostService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/campus/post")
public class CampusPostController extends BaseController {

    @Autowired
    private PostService postService;

    @Autowired
    private PostCommentService postCommentService;

    @PreAuthorize("@ss.hasPermi('campus:community:list')")
    @GetMapping("/list")
    public TableDataInfo list(CeCommunityPost query) {
        startPage();
        LambdaQueryWrapper<CeCommunityPost> qw = new LambdaQueryWrapper<>();
        qw.like(StringUtils.isNotEmpty(query.getContent()), CeCommunityPost::getContent, query.getContent());
        qw.eq(StringUtils.isNotEmpty(query.getStatus()), CeCommunityPost::getStatus, query.getStatus());
        qw.eq(StringUtils.isNotEmpty(query.getDelFlag()), CeCommunityPost::getDelFlag, query.getDelFlag());
        qw.orderByDesc(CeCommunityPost::getCreateTime);
        List<CeCommunityPost> list = postService.list(qw);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('campus:community:query')")
    @GetMapping("/{postId}")
    public AjaxResult getInfo(@PathVariable Long postId) {
        CeCommunityPost post = postService.getById(postId);
        if (post == null) {
            return error("帖子不存在");
        }
        List<CePostComment> comments = postCommentService.getCommentsByPostId(postId);
        AjaxResult ajax = AjaxResult.success(post);
        ajax.put("comments", comments);
        return ajax;
    }

    @PreAuthorize("@ss.hasPermi('campus:community:remove')")
    @DeleteMapping("/{postId}")
    public AjaxResult remove(@PathVariable Long postId) {
        boolean isAdmin = true;
        boolean deleted = postService.deletePost(postId, null, isAdmin);
        return deleted ? AjaxResult.success() : AjaxResult.error("帖子不存在");
    }
}
