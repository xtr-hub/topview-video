package com.topview.provider;

import com.topview.annotation.ProviderSQL;
import com.topview.entity.Video;
import com.topview.message.CacheRebuildMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public class VideoProvider {

    public ProviderSQL listByIds(List<Long> ids){
        if (ids == null || ids.isEmpty()) {
            return new ProviderSQL("SELECT * FROM video WHERE 1=0", new Object[0]);
        }

        StringBuilder sql = new StringBuilder("SELECT id, video, video_cover, user_id, video_name, video_duration, liked_count, comments_count, status, play_count, collection_count, forward_count, video_size, create_time, update_time ");
        sql.append("FROM video WHERE id IN (");
        StringJoiner sj = new StringJoiner(", ");
        ids.forEach(id -> sj.add("?"));

        sql.append(sj).append(")");
        return new ProviderSQL(sql.toString(), ids.toArray());
    }

    public ProviderSQL listAllPublishedBySort(String sort) {
        String orderBy;
        switch (sort) {
            case "hot":  orderBy = "play_count DESC, id ASC"; break;
            case "like": orderBy = "liked_count DESC, id ASC"; break;
            default:     orderBy = "create_time DESC, id ASC"; break;
        }
        String sql = "SELECT id, video, video_cover, user_id, video_name, video_duration, "
                + "liked_count, comments_count, status, play_count, collection_count, "
                + "forward_count, video_size, create_time, update_time "
                + "FROM video WHERE status = 1 ORDER BY " + orderBy;
        return new ProviderSQL(sql, new Object[0]);
    }

    public ProviderSQL listAllPublished() {
        String sql = "SELECT id, video, video_cover, user_id, video_name, video_duration, "
                + "liked_count, comments_count, status, play_count, collection_count, "
                + "forward_count, video_size, create_time, update_time "
                + "FROM video WHERE status = 1 ORDER BY id ASC";
        return new ProviderSQL(sql, new Object[0]);
    }

    public ProviderSQL listVideosNotIn(List<Long> excludeIds, String sort, int limit) {
        if (excludeIds == null || excludeIds.isEmpty()) {
            String sql = "SELECT id, video, video_cover, user_id, video_name, video_duration, "
                    + "liked_count, comments_count, status, play_count, collection_count, "
                    + "forward_count, video_size, create_time, update_time "
                    + "FROM video WHERE status = 1 ORDER BY id ASC LIMIT ?";
            return new ProviderSQL(sql, new Object[]{limit});
        }

        StringBuilder sql = new StringBuilder(
                "SELECT id, video, video_cover, user_id, video_name, video_duration, "
                + "liked_count, comments_count, status, play_count, collection_count, "
                + "forward_count, video_size, create_time, update_time "
                + "FROM video WHERE status = 1 AND id NOT IN (");

        StringJoiner sj = new StringJoiner(", ");
        excludeIds.forEach(id -> sj.add("?"));
        sql.append(sj).append(") ORDER BY id ASC LIMIT ?");

        List<Object> params = new ArrayList<>(excludeIds);
        params.add(limit);
        return new ProviderSQL(sql.toString(), params.toArray());
    }

    public ProviderSQL deleteById(Long id) {
        String sql = "DELETE FROM video WHERE id = ?";
        return new ProviderSQL(sql, new Object[]{id});
    }

    public ProviderSQL update(Video video) {
        StringBuilder sql = new StringBuilder("UPDATE video SET ");
        List<Object> params = new ArrayList<>();

        if (video.getVideoName() != null) {
            sql.append("video_name = ?, ");
            params.add(video.getVideoName());
        }
        if (video.getVideoCover() != null) {
            sql.append("video_cover = ?, ");
            params.add(video.getVideoCover());
        }
        if (video.getStatus() != null) {
            sql.append("status = ?, ");
            params.add(video.getStatus());
        }
        if (video.getUpdateTime() != null) {
            sql.append("update_time = ?, ");
            params.add(video.getUpdateTime());
        }

        if (params.isEmpty()) {
            throw new IllegalArgumentException("至少需要一个非 null 字段");
        }
        sql.setLength(sql.length() - 2);

        sql.append(" WHERE id = ?");
        params.add(video.getId());

        return new ProviderSQL(sql.toString(), params.toArray());
    }

    public ProviderSQL countAllVideos() {
        String sql = "SELECT COUNT(*) FROM video";
        return new ProviderSQL(sql, new Object[0]);
    }

    public ProviderSQL listAllForAdmin(Integer offset, Integer size, Byte status, String keyword) {
        StringBuilder sql = new StringBuilder(
                "SELECT v.*, u.username, u.image AS user_image "
                + "FROM video v LEFT JOIN user u ON v.user_id = u.id ");
        List<Object> params = new ArrayList<>();

        boolean hasWhere = false;
        if (status != null) {
            sql.append("WHERE v.status = ? ");
            params.add(status);
            hasWhere = true;
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(hasWhere ? "AND " : "WHERE ");
            sql.append("v.video_name LIKE CONCAT('%', ?, '%') ");
            params.add(keyword);
        }

        sql.append("ORDER BY v.create_time DESC LIMIT ? OFFSET ?");
        params.add(size);
        params.add(offset);

        return new ProviderSQL(sql.toString(), params.toArray());
    }

    public ProviderSQL listForRecommend(List<Long> excludeIds, int offset, int limit) {
        List<Object> params = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT id, video, video_cover, user_id, video_name, video_duration, "
                + "liked_count, comments_count, status, play_count, collection_count, "
                + "forward_count, video_size, create_time, update_time "
                + "FROM video WHERE status = 1");

        if (excludeIds != null && !excludeIds.isEmpty()) {
            sql.append(" AND id NOT IN (");
            StringJoiner sj = new StringJoiner(", ");
            excludeIds.forEach(id -> sj.add("?"));
            sql.append(sj).append(")");
            params.addAll(excludeIds);
        }

        sql.append(" ORDER BY (play_count * 0.4 + liked_count * 0.4 + collection_count * 0.2) DESC, create_time DESC ");
        sql.append("LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        return new ProviderSQL(sql.toString(), params.toArray());
    }

    public ProviderSQL updatePlayCount(Long videoId, Integer plusPlayCount){
        String sql = "update video set play_count = play_count + ? where id = ?";
        return new ProviderSQL(sql, new Object[]{plusPlayCount, videoId});
    }

    public ProviderSQL incrementLikedCount(Long videoId) {
        String sql = "update video set liked_count = liked_count + 1 where id = ?";
        return new ProviderSQL(sql, new Object[]{videoId});
    }

    public ProviderSQL decrementLikedCount(Long videoId) {
        String sql = "update video set liked_count = greatest(liked_count - 1, 0) where id = ?";
        return new ProviderSQL(sql, new Object[]{videoId});
    }

    public ProviderSQL incrementCollectionCount(Long videoId) {
        String sql = "update video set collection_count = collection_count + 1 where id = ?";
        return new ProviderSQL(sql, new Object[]{videoId});
    }

    public ProviderSQL decrementCollectionCount(Long videoId) {
        String sql = "update video set collection_count = greatest(collection_count - 1, 0) where id = ?";
        return new ProviderSQL(sql, new Object[]{videoId});
    }

    public ProviderSQL listByUserId(Long userId, Integer offset, Integer size) {
        String sql = "SELECT id, video, video_cover, user_id, video_name, video_duration, "
                + "liked_count, comments_count, status, play_count, collection_count, "
                + "forward_count, video_size, create_time, update_time "
                + "FROM video WHERE user_id = ? ORDER BY create_time DESC LIMIT ? OFFSET ?";
        return new ProviderSQL(sql, new Object[]{userId, size, offset});
    }

    public ProviderSQL countByUserId(Long userId) {
        String sql = "SELECT COUNT(*) FROM video WHERE user_id = ?";
        return new ProviderSQL(sql, new Object[]{userId});
    }
}
