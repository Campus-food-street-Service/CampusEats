package com.campuseats.business.favorite.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.business.favorite.domain.CeFavorite;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户收藏 Mapper接口
 */
@Mapper
public interface CeFavoriteMapper extends BaseMapper<CeFavorite> {
}
