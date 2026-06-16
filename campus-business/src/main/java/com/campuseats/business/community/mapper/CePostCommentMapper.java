package com.campuseats.business.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.business.community.domain.CePostComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CePostCommentMapper extends BaseMapper<CePostComment> {

    @Select("SELECT COUNT(*) FROM ce_post_comment WHERE post_id = #{postId} AND del_flag = '0'")
    int countByPostId(@Param("postId") Long postId);

    @Update("UPDATE ce_post_comment SET del_flag = '2', update_time = NOW() WHERE id = #{commentId} AND del_flag = '0'")
    int softDeleteById(@Param("commentId") Long commentId);

    @Select("SELECT * FROM ce_post_comment WHERE post_id = #{postId} AND del_flag = '0' ORDER BY create_time ASC")
    List<CePostComment> selectCommentsByPostId(@Param("postId") Long postId);

    @Select("<script>SELECT * FROM ce_post_comment WHERE parent_id IN <foreach item='pid' collection='parentIds' open='(' separator=',' close=')'>#{pid}</foreach> AND del_flag = '0' ORDER BY create_time ASC</script>")
    List<CePostComment> selectRepliesByParentIds(@Param("parentIds") List<Long> parentIds);
}
