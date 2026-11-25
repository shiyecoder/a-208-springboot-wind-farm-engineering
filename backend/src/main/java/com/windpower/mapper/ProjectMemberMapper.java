package com.windpower.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.windpower.entity.ProjectMember;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 项目成员Mapper接口
 */
public interface ProjectMemberMapper extends BaseMapper<ProjectMember> {

    /** 查询项目成员列表(关联用户信息) */
    List<ProjectMember> selectMembersWithUser(@Param("projectId") Long projectId);
}
