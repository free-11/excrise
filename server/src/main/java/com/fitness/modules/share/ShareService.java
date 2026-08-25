package com.fitness.modules.share;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fitness.common.BusinessException;
import com.fitness.modules.session.SessionService;
import com.fitness.modules.session.entity.Session;
import com.fitness.modules.session.vo.SessionDetailVO;
import com.fitness.modules.share.entity.ShareLink;
import com.fitness.modules.share.mapper.ShareLinkMapper;
import com.fitness.modules.share.vo.ShareLinkVO;
import com.fitness.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShareService {
    // Keep the legacy non-null database column compatible while treating links as permanent.
    private static final LocalDateTime PERMANENT_EXPIRY = LocalDateTime.of(9999, 12, 31, 23, 59, 59);

    private final ShareLinkMapper shareLinkMapper;
    private final SessionService sessionService;

    public ShareLinkVO createForSession(Long sessionId) {
        Session session = sessionService.requireOwnedCompleted(sessionId, UserContext.getUserId());
        ShareLink existing = shareLinkMapper.selectOne(new LambdaQueryWrapper<ShareLink>()
                .eq(ShareLink::getSessionId, sessionId)
                .eq(ShareLink::getUserId, UserContext.getUserId())
                .eq(ShareLink::getRevoked, 0)
                .orderByDesc(ShareLink::getId)
                .last("LIMIT 1"));
        if (existing != null) {
            return toVO(existing);
        }
        ShareLink link = new ShareLink();
        link.setToken(UUID.randomUUID().toString().replace("-", ""));
        link.setSessionId(session.getId());
        link.setUserId(UserContext.getUserId());
        link.setExpiresAt(PERMANENT_EXPIRY);
        link.setRevoked(0);
        shareLinkMapper.insert(link);
        return toVO(link);
    }

    public SessionDetailVO resolve(String token) {
        if (token == null || token.isBlank()) {
            throw new BusinessException(404, "分享链接不存在");
        }
        ShareLink link = shareLinkMapper.selectOne(new LambdaQueryWrapper<ShareLink>()
                .eq(ShareLink::getToken, token)
                .eq(ShareLink::getRevoked, 0));
        if (link == null) {
            throw new BusinessException(410, "分享链接已过期");
        }
        return sessionService.sharedDetail(link.getSessionId());
    }

    private ShareLinkVO toVO(ShareLink link) {
        ShareLinkVO vo = new ShareLinkVO();
        vo.setSessionId(link.getSessionId());
        vo.setToken(link.getToken());
        // The field remains in the response for backward compatibility, but links no longer expire.
        vo.setExpiresAt(null);
        return vo;
    }
}
