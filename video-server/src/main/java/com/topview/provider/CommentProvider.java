package com.topview.provider;

import com.topview.annotation.ProviderSQL;
import com.topview.entity.Comment;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;

public class CommentProvider {

    public ProviderSQL insert(Comment comment) {
        String sql = "INSERT INTO comment (video_id, user_id, content, parent_id, create_time) VALUES (?, ?, ?, ?, ?)";
        return new ProviderSQL(sql, new Object[]{
                comment.getVideoId(),
                comment.getUserId(),
                comment.getContent(),
                comment.getParentId(),
                LocalDateTime.now()
        });
    }

    public ProviderSQL listByVideoId(Long videoId, Integer offset, Integer size) {
        String sql = "SELECT c.*, u.username, u.image AS user_image "
                + "FROM comment c LEFT JOIN user u ON c.user_id = u.id "
                + "WHERE c.video_id = ? "
                + "ORDER BY c.create_time DESC LIMIT ? OFFSET ?";
        return new ProviderSQL(sql, new Object[]{videoId, size, offset});
    }

    public ProviderSQL listByVideoId(Long videoId){
        String sql = "select c.*, u.username, u.image AS user_image " +
                "FROM comment c LEFT JOIN user u ON c.user_id = u.id " +
                "WHERE c.video_id = ? " +
                "ORDER BY c.create_time, id DESC";
        return new ProviderSQL(sql, videoId);
    }

    public ProviderSQL countByVideoId(Long videoId) {
        String sql = "SELECT COUNT(*) FROM comment WHERE video_id = ?";
        return new ProviderSQL(sql, new Object[]{videoId});
    }

    public ProviderSQL findById(Long id) {
        String sql = "SELECT * FROM comment WHERE id = ?";
        return new ProviderSQL(sql, new Object[]{id});
    }

    public ProviderSQL incrementLikeCount(Long id) {
        String sql = "UPDATE comment SET liked_count = liked_count + 1 WHERE id = ?";
        return new ProviderSQL(sql, new Object[]{id});
    }

    public ProviderSQL decrementLikeCount(Long id) {
        String sql = "UPDATE comment SET liked_count = GREATEST(liked_count - 1, 0) WHERE id = ?";
        return new ProviderSQL(sql, new Object[]{id});
    }

    public ProviderSQL deleteById(Long id) {
        String sql = "DELETE FROM comment WHERE id = ?";
        return new ProviderSQL(sql, new Object[]{id});
    }

    public ProviderSQL incrementVideoComments(Long videoId) {
        String sql = "UPDATE video SET comments_count = comments_count + 1 WHERE id = ?";
        return new ProviderSQL(sql, new Object[]{videoId});
    }

    public ProviderSQL decrementVideoComments(Long videoId) {
        String sql = "UPDATE video SET comments_count = GREATEST(comments_count - 1, 0) WHERE id = ?";
        return new ProviderSQL(sql, new Object[]{videoId});
    }

    public ProviderSQL countAllComments() {
        String sql = "SELECT COUNT(*) FROM comment";
        return new ProviderSQL(sql, new Object[0]);
    }

    public ProviderSQL listAllComments(Integer offset, Integer size, String keyword) {
        StringBuilder sql = new StringBuilder(
                "SELECT c.*, u.username, u.image AS user_image "
                + "FROM comment c LEFT JOIN user u ON c.user_id = u.id ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append("WHERE c.content LIKE CONCAT('%', ?, '%') ");
            params.add(keyword);
        }

        sql.append("ORDER BY c.create_time DESC LIMIT ? OFFSET ?");
        params.add(size);
        params.add(offset);

        return new ProviderSQL(sql.toString(), params.toArray());
    }

    public ProviderSQL deleteAll(List<Comment> comments){
        StringJoiner stringJoiner = new StringJoiner(", ");
        List<Long> ids = comments.stream().map(Comment::getId).filter(Objects::nonNull)
                .toList();
        ids.forEach(id -> stringJoiner.add("?"));
        String sql = "delete from comment " +
                "where id in (" + stringJoiner.toString() + ")";
        return new ProviderSQL(sql, ids.toArray());
    }
}
