package com.fitness.modules.share;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.fitness.modules.session.SessionService;
import com.fitness.modules.session.entity.Session;
import com.fitness.modules.session.vo.SessionDetailVO;
import com.fitness.modules.share.entity.ShareLink;
import com.fitness.modules.share.mapper.ShareLinkMapper;
import com.fitness.modules.share.vo.ShareLinkVO;
import com.fitness.security.UserContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShareServiceTest {
    @Mock
    private ShareLinkMapper shareLinkMapper;
    @Mock
    private SessionService sessionService;

    private ShareService service;

    @BeforeEach
    void setUp() {
        service = new ShareService(shareLinkMapper, sessionService);
        UserContext.set(7L);
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void create_reuses_active_link_for_same_session() {
        Session session = new Session();
        session.setId(12L);
        session.setStatus(2);
        ShareLink existing = new ShareLink();
        existing.setSessionId(12L);
        existing.setToken("existing-token");
        existing.setUserId(7L);
        existing.setRevoked(0);
        existing.setExpiresAt(LocalDateTime.now().plusDays(1));
        when(sessionService.requireOwnedCompleted(12L, 7L)).thenReturn(session);
        when(shareLinkMapper.selectOne(any(Wrapper.class))).thenReturn(existing);

        ShareLinkVO result = service.createForSession(12L);

        assertEquals("existing-token", result.getToken());
        verify(shareLinkMapper, never()).insert(any(ShareLink.class));
    }

    @Test
    void create_new_link_is_permanent() {
        Session session = new Session();
        session.setId(12L);
        session.setStatus(2);
        when(sessionService.requireOwnedCompleted(12L, 7L)).thenReturn(session);
        when(shareLinkMapper.selectOne(any(Wrapper.class))).thenReturn(null);

        ShareLinkVO result = service.createForSession(12L);

        assertNotNull(result.getToken());
        assertNull(result.getExpiresAt());
        verify(shareLinkMapper).insert(argThat((ShareLink link) -> link.getExpiresAt().getYear() == 9999));
    }

    @Test
    void resolve_returns_read_only_detail_for_valid_token() {
        ShareLink link = new ShareLink();
        link.setSessionId(12L);
        link.setToken("valid-token");
        link.setRevoked(0);
        link.setExpiresAt(LocalDateTime.now().plusDays(1));
        when(shareLinkMapper.selectOne(any(Wrapper.class))).thenReturn(link);
        SessionDetailVO detail = new SessionDetailVO();
        detail.setId(12L);
        when(sessionService.sharedDetail(12L)).thenReturn(detail);

        assertSame(detail, service.resolve("valid-token"));
        verify(sessionService).sharedDetail(12L);
    }

    @Test
    void resolve_accepts_legacy_link_without_expiry() {
        ShareLink link = new ShareLink();
        link.setSessionId(12L);
        link.setToken("permanent-token");
        link.setRevoked(0);
        link.setExpiresAt(null);
        when(shareLinkMapper.selectOne(any(Wrapper.class))).thenReturn(link);
        SessionDetailVO detail = new SessionDetailVO();
        detail.setId(12L);
        when(sessionService.sharedDetail(12L)).thenReturn(detail);

        assertSame(detail, service.resolve("permanent-token"));
    }
}
