package com.campuseats.business.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.business.community.domain.CeCommunityPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CeCommunityPostMapper extends BaseMapper<CeCommunityPost> {

    List<CeCommunityPost> selectFeed(@Param("offset") Integer offset, @Param("limit") Integer limit);

    List<CeCommunityPost> selectFeedHot(@Param("offset") Integer offset, @Param("limit") Integer limit);

    @Select("SELECT COUNT(*) FROM ce_community_post WHERE status = 'PUBLISHED' AND del_flag = '0'")
    Long countFeed();

    @Update("UPDATE ce_community_post SET view_count = view_count + 1 WHERE id = #{postId}")
    int incrementViewCount(@Param("postId") Long postId);

    @Update("UPDATE ce_community_post SET del_flag = '2', update_time = NOW() WHERE id = #{postId} AND del_flag = '0'")
    int softDeleteById(@Param("postId") Long postId);

    @Update("UPDATE ce_community_post SET like_count = like_count + 1 WHERE id = #{postId}")
    int incrementLikeCount(@Param("postId") Long postId);

    @Update("UPDATE ce_community_post SET like_count = GREATEST(like_count - 1, 0) WHERE id = #{postId} AND like_count > 0")
    int decrementLikeCount(@Param("postId") Long postId);
}
