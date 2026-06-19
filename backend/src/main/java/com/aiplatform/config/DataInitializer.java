package com.aiplatform.config;

import com.aiplatform.demand.Demand;
import com.aiplatform.demand.mapper.DemandMapper;
import com.aiplatform.developer.DeveloperProfile;
import com.aiplatform.developer.mapper.DeveloperProfileMapper;
import com.aiplatform.servicepackage.ServicePackage;
import com.aiplatform.servicepackage.mapper.ServicePackageMapper;
import com.aiplatform.user.User;
import com.aiplatform.user.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    @Bean
    public ApplicationRunner initData(
            UserService userService,
            PasswordEncoder encoder,
            DeveloperProfileMapper devMapper,
            ServicePackageMapper svcMapper,
            DemandMapper demandMapper
    ) {
        return args -> {
            User admin  = ensure(userService, encoder, "admin",       "admin123456",   "系统管理员",   "ADMIN");
            User dev    = ensure(userService, encoder, "dev_demo",    "dev123456",     "AI 工程师小张", "DEVELOPER");
            User client = ensure(userService, encoder, "client_demo", "client123456",  "需求方小王",     "CLIENT");
            User dev2   = ensure(userService, encoder, "dev_cv",      "dev123456",     "CV 工程师小李", "DEVELOPER");
            User client2 = ensure(userService, encoder, "client_ops", "client123456",  "运营负责人小赵", "CLIENT");

            ensureDeveloperProfile(devMapper, dev);
            ensureServicePackage(svcMapper, dev);
            ensureDemand(demandMapper, client);
            ensureDeveloperProfile(devMapper, dev2);
            ensureServicePackage(svcMapper, dev2);
            ensureDemand(demandMapper, client2);
        };
    }

    private User ensure(UserService userService, PasswordEncoder encoder, String username, String rawPwd, String nickname, String role) {
        User exist = userService.findByUsername(username);
        if (exist != null) return exist;
        User u = new User();
        u.setUsername(username);
        u.setPasswordHash(encoder.encode(rawPwd));
        u.setNickname(nickname);
        u.setRole(role);
        u.setStatus("ACTIVE");
        u.setCreatedAt(OffsetDateTime.now());
        u.setUpdatedAt(OffsetDateTime.now());
        userService.save(u);
        log.info("[INIT] created default user {} ({})", username, role);
        return u;
    }

    private void ensureDeveloperProfile(DeveloperProfileMapper devMapper, User dev) {
        DeveloperProfile exist = devMapper.selectOne(
                new LambdaQueryWrapper<DeveloperProfile>().eq(DeveloperProfile::getUserId, dev.getId())
        );
        if (exist != null) return;
        DeveloperProfile p = new DeveloperProfile();
        p.setUserId(dev.getId());
        p.setTitle("LLM 应用工程师 · RAG / Agent / 私有化部署");
        p.setBio("8 年研发经验，近 3 年专注 LLM 应用落地。\n擅长 RAG 知识库、Agent 工作流、私有化大模型部署与微调，已交付 20+ 企业项目。");
        p.setSkills("LangChain, LangGraph, RAG, Agent, vLLM, FastAPI, PostgreSQL, pgvector, Docker, Kubernetes");
        p.setServiceCategories("RAG 知识库, Agent 智能体, 大模型部署, LLM 微调");
        p.setYearsOfExperience(8);
        p.setPriceMin(new BigDecimal("5000"));
        p.setPriceMax(new BigDecimal("80000"));
        p.setAvailableStatus("AVAILABLE");
        p.setLocation("北京 · 远程可");
        p.setRating(new BigDecimal("4.90"));
        p.setCaseDescription("· 某券商研报智能问答 RAG 系统\n· 某制造业 ERP 知识库 Agent\n· 私有化 Qwen2 14B 部署 + 行业微调");
        p.setAuditStatus("APPROVED");
        p.setCreatedAt(OffsetDateTime.now());
        p.setUpdatedAt(OffsetDateTime.now());
        devMapper.insert(p);
        log.info("[INIT] created demo developer profile for uid={}", dev.getId());
    }

    private void ensureServicePackage(ServicePackageMapper svcMapper, User dev) {
        Long exist = svcMapper.selectCount(
                new LambdaQueryWrapper<ServicePackage>().eq(ServicePackage::getDeveloperUserId, dev.getId())
        );
        if (exist != null && exist > 0) return;
        ServicePackage s = new ServicePackage();
        s.setDeveloperUserId(dev.getId());
        s.setTitle("RAG 知识库系统开发（标准版）");
        s.setCategory("RAG 知识库");
        s.setDescription("基于 LangChain + pgvector + FastAPI 的企业知识库问答系统。\n包含文档解析、切分、向量化、检索、问答、引用追踪、权限控制。");
        s.setDeliverables("· 完整源码 + 部署文档\n· Docker Compose 一键启动\n· 后台管理界面\n· 检索 / 问答 / 引用 三套接口");
        s.setExclusions("· 不包含硬件采购\n· 不包含商业大模型 API 充值\n· 不包含线上长期运维");
        s.setPrice(new BigDecimal("18000"));
        s.setDeliveryDays(14);
        s.setAfterSales("交付后 30 天内免费修复 Bug，可付费续约长期运维。");
        s.setStatus("ONLINE");
        s.setAuditStatus("APPROVED");
        s.setCreatedAt(OffsetDateTime.now());
        s.setUpdatedAt(OffsetDateTime.now());
        svcMapper.insert(s);
        log.info("[INIT] created demo service package for uid={}", dev.getId());
    }

    private void ensureDemand(DemandMapper demandMapper, User client) {
        Long exist = demandMapper.selectCount(
                new LambdaQueryWrapper<Demand>().eq(Demand::getClientUserId, client.getId())
        );
        if (exist != null && exist > 0) return;
        Demand d = new Demand();
        d.setClientUserId(client.getId());
        d.setTitle("企业内部知识库问答系统开发");
        d.setCategory("RAG 知识库");
        d.setDescription("我司有约 5000 份 PDF/Word 内部文档，希望搭建一套支持自然语言问答 + 引用溯源的知识库系统。\n要求私有化部署、支持权限分级、可对接现有 SSO。");
        d.setSkills("LangChain, RAG, pgvector, FastAPI, Vue3");
        d.setBudgetMin(new BigDecimal("15000"));
        d.setBudgetMax(new BigDecimal("30000"));
        d.setExpectedDeliveryDays(20);
        d.setRemote(Boolean.TRUE);
        d.setStatus("PUBLISHED");
        d.setAuditStatus("APPROVED");
        d.setCreatedAt(OffsetDateTime.now());
        d.setUpdatedAt(OffsetDateTime.now());
        demandMapper.insert(d);
        log.info("[INIT] created demo demand for uid={}", client.getId());
    }
}
