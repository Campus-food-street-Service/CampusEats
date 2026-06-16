package com.campuseats.business.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.business.community.domain.CeComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CeCommentMapper extends BaseMapper<CeComment> {

    List<CeComment> selectTopLevelComments(@Param("postId") Long postId, @Param("offset") Integer offset, @Param("limit") Integer limit);

    @Select("SELECT COUNT(*) FROM ce_comment WHERE post_id = #{postId} AND parent_id IS NULL AND del_flag = '0'")
    Long countTopLevelComments(@Param("postId") Long postId);

    @Select("SELECT * FROM ce_comment WHERE parent_id = #{parentId} AND del_flag = '0' ORDER BY create_time ASC")
    List<CeComment> selectReplies(@Param("parentId") Long parentId);

    @Update("UPDATE ce_comment SET del_flag = '2' WHERE id = #{commentId} AND del_flag = '0'")
    int softDeleteById(@Param("commentId") Long commentId);
}
