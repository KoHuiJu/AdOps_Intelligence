package com.adops.init;

import com.adops.entity.*;
import com.adops.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final BrandRepository brandRepository;
    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;
    private final CampaignRepository campaignRepository;
    private final DailyMetricRepository dailyMetricRepository;
    private final IssueRepository issueRepository;
    private final MemoRepository memoRepository;

    private final Random random = new Random(42);

    @Override
    public void run(String... args) {
        log.info("Initializing demo data...");

        List<Brand> brands = createBrands();
        List<Channel> channels = createChannels();
        List<User> users = createUsers();
        List<Campaign> campaigns = createCampaigns(brands, channels, users);
        createDailyMetrics(campaigns);
        createIssues(campaigns);
        createMemos(campaigns, users);

        log.info("Demo data initialization complete. Created {} campaigns.", campaigns.size());
    }

    private List<Brand> createBrands() {
        String[] names = {"나이키코리아", "삼성전자", "스타벅스코리아", "쿠팡", "현대자동차", "배달의민족"};
        List<Brand> brands = new ArrayList<>();
        for (String name : names) {
            Brand b = new Brand();
            b.setName(name);
            brands.add(brandRepository.save(b));
        }
        return brands;
    }

    private List<Channel> createChannels() {
        String[][] channelData = {
                {"Google Ads", "SEARCH"},
                {"Meta Ads", "SOCIAL"},
                {"Naver SA", "SEARCH"},
                {"Kakao Moment", "DISPLAY"},
                {"YouTube Ads", "VIDEO"}
        };
        List<Channel> channels = new ArrayList<>();
        for (String[] data : channelData) {
            Channel c = new Channel();
            c.setName(data[0]);
            c.setType(data[1]);
            channels.add(channelRepository.save(c));
        }
        return channels;
    }

    private List<User> createUsers() {
        String[][] userData = {
                {"김운영", "kim.ops@adops.co.kr", "ADMIN"},
                {"이마케터", "lee.marketer@adops.co.kr", "MANAGER"},
                {"박광고", "park.ads@adops.co.kr", "MANAGER"},
                {"최분석", "choi.analytics@adops.co.kr", "MANAGER"}
        };
        List<User> users = new ArrayList<>();
        for (String[] data : userData) {
            User u = new User();
            u.setName(data[0]);
            u.setEmail(data[1]);
            u.setRole(data[2]);
            users.add(userRepository.save(u));
        }
        return users;
    }

    private List<Campaign> createCampaigns(List<Brand> brands, List<Channel> channels, List<User> users) {
        // Campaign definitions: name, brandIndex, channelIndex, managerIndex, status, objective, dailyBudget, totalBudget, targetCtr, targetRoas
        Object[][] campaignDefs = {
                {"나이키 봄 신상 프로모션", 0, 1, 1, CampaignStatus.ACTIVE, "브랜드 인지도 향상", 3000000, 90000000, 3.5, 4.0},
                {"삼성 갤럭시 S24 런칭", 1, 0, 2, CampaignStatus.ACTIVE, "제품 출시 홍보", 5000000, 150000000, 2.8, 5.0},
                {"스타벅스 시즌 음료 홍보", 2, 1, 1, CampaignStatus.ACTIVE, "신메뉴 판매 촉진", 1500000, 45000000, 4.2, 3.5},
                {"쿠팡 로켓배송 캠페인", 3, 0, 3, CampaignStatus.ACTIVE, "앱 설치 및 전환", 8000000, 240000000, 3.0, 6.0},
                {"현대 아이오닉6 디지털", 4, 4, 2, CampaignStatus.ACTIVE, "시승 예약 유도", 4000000, 120000000, 2.5, 3.8},
                {"배민 신규 가입 프로모션", 5, 1, 1, CampaignStatus.ACTIVE, "신규 회원 확보", 2500000, 75000000, 3.8, 4.5},
                {"나이키 에어맥스 리타겟팅", 0, 3, 3, CampaignStatus.ACTIVE, "구매 전환 유도", 1000000, 30000000, 5.0, 7.0},
                {"삼성 TV 네이버 검색광고", 1, 2, 2, CampaignStatus.ACTIVE, "검색 점유율 확보", 2000000, 60000000, 3.2, 4.2},
                {"스타벅스 카카오 디스플레이", 2, 3, 1, CampaignStatus.ACTIVE, "매장 방문 유도", 800000, 24000000, 1.8, 2.5},
                {"쿠팡 유튜브 브랜딩", 3, 4, 3, CampaignStatus.ACTIVE, "브랜드 영상 조회", 6000000, 180000000, 1.5, 2.0},
                {"현대 제네시스 프리미엄", 4, 0, 2, CampaignStatus.PAUSED, "프리미엄 세그먼트 타겟", 3500000, 105000000, 2.0, 3.0},
                {"배민 겨울 프로모션", 5, 2, 1, CampaignStatus.PAUSED, "겨울 시즌 매출", 1200000, 36000000, 3.5, 4.0},
                {"나이키 러닝화 검색", 0, 2, 3, CampaignStatus.PAUSED, "러닝화 카테고리 1위", 1800000, 54000000, 4.0, 5.5},
                {"삼성 가전 연말 세일", 1, 1, 2, CampaignStatus.COMPLETED, "연말 매출 목표 달성", 7000000, 210000000, 2.5, 4.8},
                {"쿠팡 블랙프라이데이", 3, 0, 3, CampaignStatus.COMPLETED, "블프 매출 극대화", 10000000, 300000000, 3.5, 8.0},
                {"현대 캐스퍼 출시", 4, 1, 2, CampaignStatus.DRAFT, "소형 SUV 인지도", 2000000, 60000000, 3.0, 3.5},
                {"배민 B마트 확장", 5, 3, 1, CampaignStatus.DRAFT, "B마트 서비스 인지도", 1500000, 45000000, 2.5, 3.0}
        };

        List<Campaign> campaigns = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Object[] def : campaignDefs) {
            Campaign c = new Campaign();
            c.setName((String) def[0]);
            c.setBrand(brands.get((int) def[1]));
            c.setChannel(channels.get((int) def[2]));
            c.setManager(users.get((int) def[3]));
            c.setStatus((CampaignStatus) def[4]);
            c.setObjective((String) def[5]);
            c.setDailyBudget(BigDecimal.valueOf((int) def[6]));
            c.setTotalBudget(BigDecimal.valueOf((int) def[7]));
            c.setTargetCtr((Double) def[8]);
            c.setTargetRoas((Double) def[9]);

            if (c.getStatus() == CampaignStatus.COMPLETED) {
                c.setStartDate(today.minusDays(60));
                c.setEndDate(today.minusDays(1));
            } else if (c.getStatus() == CampaignStatus.DRAFT) {
                c.setStartDate(today.plusDays(7));
                c.setEndDate(today.plusDays(37));
            } else {
                c.setStartDate(today.minusDays(29));
                c.setEndDate(today.plusDays(random.nextInt(30) + 1));
            }

            campaigns.add(campaignRepository.save(c));
        }
        return campaigns;
    }

    private void createDailyMetrics(List<Campaign> campaigns) {
        LocalDate today = LocalDate.now();

        for (Campaign campaign : campaigns) {
            if (campaign.getStatus() == CampaignStatus.DRAFT) continue;

            double dailyBudget = campaign.getDailyBudget().doubleValue();
            String channelType = campaign.getChannel().getType();

            // Base CPC by channel
            double baseCpc = switch (channelType) {
                case "SEARCH" -> 800 + random.nextDouble() * 2000;
                case "SOCIAL" -> 300 + random.nextDouble() * 1000;
                case "DISPLAY" -> 200 + random.nextDouble() * 600;
                case "VIDEO" -> 1000 + random.nextDouble() * 4000;
                default -> 500;
            };

            double baseCtr = 1.5 + random.nextDouble() * 3.5; // 1.5% ~ 5%
            double baseConvRate = 2.0 + random.nextDouble() * 6.0; // 2% ~ 8%
            double revenuePerConv = 20000 + random.nextDouble() * 180000; // 20,000 ~ 200,000 KRW

            // Pick 2-3 anomaly days
            Set<Integer> anomalyDays = new HashSet<>();
            int anomalyCount = 2 + random.nextInt(2);
            while (anomalyDays.size() < anomalyCount) {
                anomalyDays.add(random.nextInt(30));
            }

            LocalDate startDate = today.minusDays(29);
            if (campaign.getStatus() == CampaignStatus.COMPLETED) {
                startDate = campaign.getStartDate();
            }

            for (int day = 0; day < 30; day++) {
                LocalDate date = startDate.plusDays(day);
                if (campaign.getStatus() == CampaignStatus.COMPLETED && date.isAfter(campaign.getEndDate())) break;
                if (campaign.getStatus() == CampaignStatus.PAUSED && day > 20) break; // stopped generating

                boolean isAnomaly = anomalyDays.contains(day);
                boolean isWeekend = date.getDayOfWeek().getValue() >= 6;
                double weekendFactor = isWeekend ? 0.7 : 1.0;

                // Daily variance ±20%
                double variance = 0.8 + random.nextDouble() * 0.4;

                double dailyCost = dailyBudget * variance * weekendFactor;
                if (isAnomaly) {
                    // Anomaly: either overspend or underspend
                    dailyCost = random.nextBoolean() ? dailyBudget * (1.3 + random.nextDouble() * 0.5) : dailyBudget * 0.3;
                }

                double effectiveCpc = baseCpc * (0.8 + random.nextDouble() * 0.4);
                if (isAnomaly && random.nextBoolean()) {
                    effectiveCpc = baseCpc * (2.0 + random.nextDouble()); // CPC spike
                }

                long clicks = Math.max(1, (long) (dailyCost / effectiveCpc));
                double effectiveCtr = baseCtr * variance * weekendFactor / 100.0;
                if (isAnomaly && random.nextBoolean()) {
                    effectiveCtr = baseCtr * 0.3 / 100.0; // CTR drop
                }
                long impressions = Math.max(clicks, (long) (clicks / Math.max(effectiveCtr, 0.005)));

                double effectiveConvRate = baseConvRate * variance / 100.0;
                int conversions = Math.max(0, (int) (clicks * effectiveConvRate));
                double revenue = conversions * revenuePerConv * (0.8 + random.nextDouble() * 0.4);

                BigDecimal costBd = BigDecimal.valueOf(dailyCost).setScale(0, RoundingMode.HALF_UP);
                BigDecimal revBd = BigDecimal.valueOf(revenue).setScale(0, RoundingMode.HALF_UP);
                double ctr = impressions > 0 ? (double) clicks / impressions * 100 : 0;
                BigDecimal cpcBd = clicks > 0 ? costBd.divide(BigDecimal.valueOf(clicks), 0, RoundingMode.HALF_UP) : BigDecimal.ZERO;
                BigDecimal cpaBd = conversions > 0 ? costBd.divide(BigDecimal.valueOf(conversions), 0, RoundingMode.HALF_UP) : BigDecimal.ZERO;
                double roas = costBd.doubleValue() > 0 ? revBd.doubleValue() / costBd.doubleValue() : 0;

                DailyMetric metric = new DailyMetric();
                metric.setCampaign(campaign);
                metric.setDate(date);
                metric.setImpressions(impressions);
                metric.setClicks(clicks);
                metric.setCost(costBd);
                metric.setConversions(conversions);
                metric.setRevenue(revBd);
                metric.setCtr(Math.round(ctr * 100.0) / 100.0);
                metric.setCpc(cpcBd);
                metric.setCpa(cpaBd);
                metric.setRoas(Math.round(roas * 100.0) / 100.0);

                dailyMetricRepository.save(metric);
            }
        }
    }

    private void createIssues(List<Campaign> campaigns) {
        LocalDate today = LocalDate.now();
        List<Campaign> activeCampaigns = campaigns.stream()
                .filter(c -> c.getStatus() == CampaignStatus.ACTIVE || c.getStatus() == CampaignStatus.PAUSED)
                .toList();

        Object[][] issueDefs = {
                {0, IssueType.BUDGET_OVERSPEND, IssueSeverity.CRITICAL, IssueStatus.OPEN,
                        "일일 예산 초과 감지", "캠페인 '{name}'의 일일 지출이 설정된 예산의 135%를 초과했습니다. 즉시 예산 조정이 필요합니다."},
                {1, IssueType.CTR_DROP, IssueSeverity.WARNING, IssueStatus.OPEN,
                        "CTR 급격한 하락", "캠페인 '{name}'의 CTR이 평균 대비 50% 이상 하락했습니다. 소재 점검이 필요합니다."},
                {2, IssueType.CPC_SPIKE, IssueSeverity.WARNING, IssueStatus.OPEN,
                        "CPC 비정상 상승", "캠페인 '{name}'의 CPC가 평균 대비 2배 이상 상승했습니다. 입찰 전략 검토가 필요합니다."},
                {3, IssueType.BUDGET_OVERSPEND, IssueSeverity.CRITICAL, IssueStatus.OPEN,
                        "예산 소진 속도 초과", "캠페인 '{name}'의 예산 소진 속도가 계획 대비 150%입니다. 페이싱 조정이 필요합니다."},
                {4, IssueType.NO_IMPRESSIONS, IssueSeverity.CRITICAL, IssueStatus.OPEN,
                        "노출 중단 감지", "캠페인 '{name}'에서 최근 2시간 동안 노출이 발생하지 않고 있습니다."},
                {5, IssueType.CONVERSION_DROP, IssueSeverity.WARNING, IssueStatus.OPEN,
                        "전환율 하락 경고", "캠페인 '{name}'의 전환율이 전일 대비 40% 하락했습니다."},
                {0, IssueType.CPC_SPIKE, IssueSeverity.WARNING, IssueStatus.ACKNOWLEDGED,
                        "CPC 상승 추세", "캠페인 '{name}'의 CPC가 3일 연속 상승 중입니다. 경쟁 입찰 환경 변화 확인 필요."},
                {1, IssueType.PACING_FAST, IssueSeverity.INFO, IssueStatus.ACKNOWLEDGED,
                        "예산 소진 빠름", "캠페인 '{name}'의 오전 예산 소진율이 60%를 초과했습니다."},
                {2, IssueType.CTR_DROP, IssueSeverity.WARNING, IssueStatus.ACKNOWLEDGED,
                        "소재 피로도 의심", "캠페인 '{name}'의 CTR이 일주일간 지속 하락 중입니다. 소재 교체를 검토해주세요."},
                {6, IssueType.BUDGET_OVERSPEND, IssueSeverity.CRITICAL, IssueStatus.RESOLVED,
                        "예산 초과 (해결됨)", "캠페인 '{name}'의 일일 예산 초과 이슈가 예산 상향 조정으로 해결되었습니다."},
                {3, IssueType.CTR_DROP, IssueSeverity.WARNING, IssueStatus.RESOLVED,
                        "CTR 하락 (해결됨)", "캠페인 '{name}'의 CTR 하락 이슈가 소재 교체 후 개선되었습니다."},
                {7, IssueType.CPC_SPIKE, IssueSeverity.INFO, IssueStatus.RESOLVED,
                        "CPC 정상화", "캠페인 '{name}'의 CPC가 입찰 전략 변경 후 정상 범위로 복귀했습니다."},
                {4, IssueType.CONVERSION_DROP, IssueSeverity.WARNING, IssueStatus.OPEN,
                        "랜딩페이지 전환 이슈", "캠페인 '{name}'의 랜딩페이지 전환율이 급격히 하락. 페이지 로딩 속도 확인 필요."},
                {5, IssueType.PACING_FAST, IssueSeverity.INFO, IssueStatus.OPEN,
                        "주말 트래픽 급증", "캠페인 '{name}'에서 주말 트래픽이 평일 대비 200% 증가. 예산 재분배 검토 필요."},
                {8, IssueType.NO_IMPRESSIONS, IssueSeverity.CRITICAL, IssueStatus.OPEN,
                        "광고 심사 지연", "캠페인 '{name}'의 신규 소재가 심사 지연으로 노출되지 않고 있습니다."},
                {9, IssueType.BUDGET_OVERSPEND, IssueSeverity.WARNING, IssueStatus.OPEN,
                        "총 예산 소진률 80% 도달", "캠페인 '{name}'의 총 예산 소진률이 80%에 도달했습니다. 예산 추가 배정 검토 필요."},
                {1, IssueType.CONVERSION_DROP, IssueSeverity.CRITICAL, IssueStatus.OPEN,
                        "전환 추적 오류 의심", "캠페인 '{name}'의 전환 수가 0으로 떨어졌습니다. 픽셀/SDK 정상 동작 확인 필요."},
                {6, IssueType.CTR_DROP, IssueSeverity.INFO, IssueStatus.RESOLVED,
                        "CTR 시즌 변동", "캠페인 '{name}'의 CTR 하락은 시즌 특성으로 확인. 정상 범위 내."},
        };

        for (Object[] def : issueDefs) {
            int campIdx = (int) def[0];
            if (campIdx >= activeCampaigns.size()) continue;

            Campaign campaign = activeCampaigns.get(campIdx);
            Issue issue = new Issue();
            issue.setCampaign(campaign);
            issue.setType((IssueType) def[1]);
            issue.setSeverity((IssueSeverity) def[2]);
            issue.setStatus((IssueStatus) def[3]);
            issue.setTitle(((String) def[4]));
            issue.setDescription(((String) def[5]).replace("{name}", campaign.getName()));
            issue.setDetectedAt(LocalDateTime.now().minusHours(random.nextInt(72)));

            if (issue.getStatus() == IssueStatus.RESOLVED) {
                issue.setResolvedAt(LocalDateTime.now().minusHours(random.nextInt(24)));
            }

            issueRepository.save(issue);
        }
    }

    private void createMemos(List<Campaign> campaigns, List<User> users) {
        String[] memoContents = {
                "소재 교체 예정 - 다음 주 월요일까지 새 크리에이티브 준비",
                "예산 조정 요청함 - 클라이언트 승인 대기 중",
                "클라이언트 미팅 후 목표 CPA 변경 (15,000원 → 12,000원)",
                "경쟁사 프로모션으로 인한 CPC 상승 모니터링 중",
                "A/B 테스트 결과: 새 소재 CTR 30% 향상 확인",
                "타겟 오디언스 확장 테스트 진행 중 (25-34 → 18-44)",
                "주말 예산 50% 감소 적용 완료",
                "네이버 품질지수 개선을 위한 키워드 정리 진행",
                "리타겟팅 윈도우 7일→14일로 확대 적용",
                "브랜드 키워드 방어 입찰 강화 필요",
                "다음 달 예산 계획서 제출 완료",
                "광고 소재 심사 반려 - 문구 수정 후 재등록 예정",
                "전환 추적 태그 점검 완료 - 정상 동작 확인",
                "캠페인 구조 개편 예정 - 광고그룹 세분화",
                "시즌 종료에 따른 예산 축소 논의 필요",
                "랜딩페이지 로딩 속도 개선 요청 (현재 4.2s → 목표 2s)",
                "클라이언트 요청: 주간 리포트에 경쟁사 분석 추가",
                "자동 입찰 전략 tCPA에서 tROAS로 변경 테스트",
                "카카오 디스플레이 신규 지면 테스트 시작",
                "유튜브 범퍼 광고 추가 집행 요청"
        };

        List<Campaign> activeCampaigns = campaigns.stream()
                .filter(c -> c.getStatus() != CampaignStatus.DRAFT)
                .toList();

        for (int i = 0; i < memoContents.length; i++) {
            Campaign campaign = activeCampaigns.get(i % activeCampaigns.size());
            User author = users.get(random.nextInt(users.size()));

            Memo memo = new Memo();
            memo.setCampaign(campaign);
            memo.setAuthor(author);
            memo.setContent(memoContents[i]);
            memoRepository.save(memo);
        }
    }
}
