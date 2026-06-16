package com.campuseats.business.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.business.community.domain.CeCommunityPostLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CeCommunityPostLikeMapper extends BaseMapper<CeCommunityPostLike> {

    @Select("SELECT post_id FROM ce_community_post_like WHERE user_id = #{userId} AND post_id IN (${postIds})")
    List<Long> selectLikedPostIds(@Param("userId") Long userId, @Param("postIds") String postIds);

    @Select("SELECT COUNT(*) FROM ce_community_post_like WHERE post_id = #{postId} AND user_id = #{userId}")
    int existsLike(@Param("postId") Long postId, @Param("userId") Long userId);
}
