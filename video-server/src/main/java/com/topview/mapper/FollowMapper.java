package com.topview.mapper;

import com.topview.annotation.DeleteProvider;
import com.topview.annotation.InsertProvider;
import com.topview.annotation.Mapper;
import com.topview.annotation.SelectProvider;
import com.topview.entity.Follow;
import com.topview.entity.User;
import com.topview.provider.FollowProvider;

import java.util.List;

@Mapper
public interface FollowMapper {

    @InsertProvider(type = FollowProvider.class, method = "insert")
    int insert(Follow follow);

    @DeleteProvider(type = FollowProvider.class, method = "deleteByUserIdAndTargetUserId")
    int deleteByUserIdAndTargetUserId(Long userId, Long targetUserId);

    @SelectProvider(type = FollowProvider.class, method = "existsByUserIdAndTargetUserId")
    Long existsByUserIdAndTargetUserId(Long userId, Long targetUserId);

    @SelectProvider(type = FollowProvider.class, method = "countFollowing")
    Long countFollowing(Long userId);

    @SelectProvider(type = FollowProvider.class, method = "countFollowers")
    Long countFollowers(Long targetUserId);

    @SelectProvider(type = FollowProvider.class, method = "listFollowing")
    List<User> listFollowing(Long userId, Integer offset, Integer size);

    @SelectProvider(type = FollowProvider.class, method = "listFollowers")
    List<User> listFollowers(Long targetUserId, Integer offset, Integer size);
}
