package com.topview.mapper;

import com.topview.annotation.*;
import com.topview.entity.Comment;
import com.topview.provider.CommentProvider;

import java.util.List;

@Mapper
public interface CommentMapper {

    @InsertProvider(type = CommentProvider.class, method = "insert")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Comment comment);

    @SelectProvider(type = CommentProvider.class, method = "listByVideoId")
    List<Comment> listByVideoId(Long videoId, Integer offset, Integer size);

    @SelectProvider(type = CommentProvider.class, method = "countByVideoId")
    Long countByVideoId(Long videoId);

    @SelectProvider(type = CommentProvider.class, method = "findById")
    Comment findById(Long id);

    @UpdateProvider(type = CommentProvider.class, method = "incrementLikeCount")
    int incrementLikeCount(Long id);

    @UpdateProvider(type = CommentProvider.class, method = "decrementLikeCount")
    int decrementLikeCount(Long id);

    @DeleteProvider(type = CommentProvider.class, method = "deleteById")
    int deleteById(Long id);

    @DeleteProvider(type = CommentProvider.class, method = "deleteAll")
    int deleteAll(List<Comment> comments);

    @SelectProvider(type = CommentProvider.class, method = "listByVideoId")
    List<Comment> listByVideoId(Long videoId);

    @UpdateProvider(type = CommentProvider.class, method = "incrementVideoComments")
    int incrementVideoComments(Long videoId);

    @UpdateProvider(type = CommentProvider.class, method = "decrementVideoComments")
    int decrementVideoComments(Long videoId);

    @SelectProvider(type = CommentProvider.class, method = "countAllComments")
    Long countAllComments();

    @SelectProvider(type = CommentProvider.class, method = "listAllComments")
    List<Comment> listAllComments(Integer offset, Integer size, String keyword);
}
