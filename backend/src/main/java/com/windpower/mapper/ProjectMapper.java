package com.windpower.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.windpower.entity.Project;
import org.apache.ibatis.annotations.Param;

/**
 * 项目Mapper接口
 */
public interface ProjectMapper extends BaseMapper<Project> {

    /** 分页查询项目列表(关联负责人姓名) */
    IPage<Project> selectProjectPage(Page<Project> page,
                                      @Param("projectName") String projectName,
                                      @Param("status") Integer status,
                                      @Param("managerId") Long managerId);

    /** 查询项目详情(含负责人) */
    Project selectProjectDetail(@Param("id") Long id);
}
