package team22.project.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import team22.project.Model.Role;
import team22.project.Model.User;
import team22.project.Model.Team;
import team22.project.Model.TeamMembership;
import team22.project.Repository.RoleRepository;
import team22.project.Repository.UserRepository;
import team22.project.Repository.TeamRepository;
import team22.project.Repository.TeamMembershipRepository;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * 数据初始化组件
 * 在应用启动时自动创建测试用户、角色、团队和团队成员关系
 * 用于开发和测试环境的数据填充
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TeamMembershipRepository teamMembershipRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // 如果数据库中已有用户，则跳过初始化
        if (userRepository.count() > 0) {
            System.out.println("数据库中已存在用户数据，跳过数据初始化");
            return;
        }

        System.out.println("开始初始化测试数据...");

        // 初始化角色
        initializeRoles();

        // 初始化用户
        initializeUsers();

        // 初始化团队
        initializeTeams();

        // 初始化团队成员关系
        initializeTeamMemberships();

        System.out.println("测试数据初始化完成！");
    }

    /**
     * 初始化系统角色
     */
    private void initializeRoles() {
        // 检查是否已存在角色
        if (roleRepository.count() == 0) {
            Role userRole = new Role(Role.ERole.ROLE_USER);
            Role modRole = new Role(Role.ERole.ROLE_MODERATOR);
            Role adminRole = new Role(Role.ERole.ROLE_ADMIN);

            roleRepository.save(userRole);
            roleRepository.save(modRole);
            roleRepository.save(adminRole);

            System.out.println("角色初始化完成：USER, MODERATOR, ADMIN");
        }
    }

    /**
     * 初始化测试用户
     */
    private void initializeUsers() {
        Role userRole = roleRepository.findByName(Role.ERole.ROLE_USER)
                .orElseThrow(() -> new RuntimeException("角色 USER 未找到"));
        Role modRole = roleRepository.findByName(Role.ERole.ROLE_MODERATOR)
                .orElseThrow(() -> new RuntimeException("角色 MODERATOR 未找到"));
        Role adminRole = roleRepository.findByName(Role.ERole.ROLE_ADMIN)
                .orElseThrow(() -> new RuntimeException("角色 ADMIN 未找到"));

        // 创建管理员用户
        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@example.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRoles(Set.of(adminRole));
        userRepository.save(admin);

        // 创建版主用户
        User moderator = new User();
        moderator.setUsername("moderator");
        moderator.setEmail("moderator@example.com");
        moderator.setPassword(passwordEncoder.encode("mod123"));
        moderator.setRoles(Set.of(modRole));
        userRepository.save(moderator);

        // 创建普通用户
        User user1 = new User();
        user1.setUsername("alice");
        user1.setEmail("alice@example.com");
        user1.setPassword(passwordEncoder.encode("alice123"));
        user1.setRoles(Set.of(userRole));
        userRepository.save(user1);

        User user2 = new User();
        user2.setUsername("bob");
        user2.setEmail("bob@example.com");
        user2.setPassword(passwordEncoder.encode("bob123"));
        user2.setRoles(Set.of(userRole));
        userRepository.save(user2);

        User user3 = new User();
        user3.setUsername("charlie");
        user3.setEmail("charlie@example.com");
        user3.setPassword(passwordEncoder.encode("charlie123"));
        user3.setRoles(Set.of(userRole));
        userRepository.save(user3);

        User user4 = new User();
        user4.setUsername("diana");
        user4.setEmail("diana@example.com");
        user4.setPassword(passwordEncoder.encode("diana123"));
        user4.setRoles(Set.of(userRole));
        userRepository.save(user4);

        User user5 = new User();
        user5.setUsername("eve");
        user5.setEmail("eve@example.com");
        user5.setPassword(passwordEncoder.encode("eve123"));
        user5.setRoles(Set.of(userRole));
        userRepository.save(user5);

        System.out.println("用户初始化完成：7个用户（1个管理员，1个版主，5个普通用户）");
    }

    /**
     * 初始化测试团队
     */
    private void initializeTeams() {
        User admin = userRepository.findByUsername("admin")
                .orElseThrow(() -> new RuntimeException("管理员用户未找到"));
        User alice = userRepository.findByUsername("alice")
                .orElseThrow(() -> new RuntimeException("用户 alice 未找到"));
        User bob = userRepository.findByUsername("bob")
                .orElseThrow(() -> new RuntimeException("用户 bob 未找到"));

        // 创建开发团队
        Team devTeam = new Team();
        devTeam.setName("开发团队");
        devTeam.setDescription("负责项目开发的核心团队");
        devTeam.setVisibility(Team.Visibility.PUBLIC);
        devTeam.setStatus(Team.Status.ACTIVE);
        devTeam.setCreatedByUserId(admin.getUsername());
        devTeam.setCreatedAt(LocalDateTime.now());
        devTeam.setUpdatedAt(LocalDateTime.now());
        teamRepository.save(devTeam);

        // 创建测试团队
        Team testTeam = new Team();
        testTeam.setName("测试团队");
        testTeam.setDescription("负责质量保证和测试工作");
        testTeam.setVisibility(Team.Visibility.PUBLIC);
        testTeam.setStatus(Team.Status.ACTIVE);
        testTeam.setCreatedByUserId(alice.getUsername());
        testTeam.setCreatedAt(LocalDateTime.now());
        testTeam.setUpdatedAt(LocalDateTime.now());
        teamRepository.save(testTeam);

        // 创建设计团队
        Team designTeam = new Team();
        designTeam.setName("设计团队");
        designTeam.setDescription("负责UI/UX设计和用户体验");
        designTeam.setVisibility(Team.Visibility.PRIVATE);
        designTeam.setStatus(Team.Status.ACTIVE);
        designTeam.setCreatedByUserId(bob.getUsername());
        designTeam.setCreatedAt(LocalDateTime.now());
        designTeam.setUpdatedAt(LocalDateTime.now());
        teamRepository.save(designTeam);

        // 创建运营团队
        Team opsTeam = new Team();
        opsTeam.setName("运营团队");
        opsTeam.setDescription("负责项目运营和推广工作");
        opsTeam.setVisibility(Team.Visibility.PUBLIC);
        opsTeam.setStatus(Team.Status.ACTIVE);
        opsTeam.setCreatedByUserId(admin.getUsername());
        opsTeam.setCreatedAt(LocalDateTime.now());
        opsTeam.setUpdatedAt(LocalDateTime.now());
        teamRepository.save(opsTeam);

        System.out.println("团队初始化完成：4个团队（开发、测试、设计、运营）");
    }

    /**
     * 初始化团队成员关系
     */
    private void initializeTeamMemberships() {
        // 获取用户和团队
        User admin = userRepository.findByUsername("admin").orElseThrow();
        User moderator = userRepository.findByUsername("moderator").orElseThrow();
        User alice = userRepository.findByUsername("alice").orElseThrow();
        User bob = userRepository.findByUsername("bob").orElseThrow();
        User charlie = userRepository.findByUsername("charlie").orElseThrow();
        User diana = userRepository.findByUsername("diana").orElseThrow();
        User eve = userRepository.findByUsername("eve").orElseThrow();

        Team devTeam = teamRepository.findByName("开发团队").orElseThrow();
        Team testTeam = teamRepository.findByName("测试团队").orElseThrow();
        Team designTeam = teamRepository.findByName("设计团队").orElseThrow();
        Team opsTeam = teamRepository.findByName("运营团队").orElseThrow();

        // 开发团队成员
        createTeamMembership(admin, devTeam, TeamMembership.MembershipRole.OWNER, TeamMembership.MembershipStatus.ACTIVE);
        createTeamMembership(alice, devTeam, TeamMembership.MembershipRole.ADMIN, TeamMembership.MembershipStatus.ACTIVE);
        createTeamMembership(bob, devTeam, TeamMembership.MembershipRole.MEMBER, TeamMembership.MembershipStatus.ACTIVE);
        createTeamMembership(charlie, devTeam, TeamMembership.MembershipRole.MEMBER, TeamMembership.MembershipStatus.ACTIVE);

        // 测试团队成员
        createTeamMembership(alice, testTeam, TeamMembership.MembershipRole.OWNER, TeamMembership.MembershipStatus.ACTIVE);
        createTeamMembership(moderator, testTeam, TeamMembership.MembershipRole.ADMIN, TeamMembership.MembershipStatus.ACTIVE);
        createTeamMembership(diana, testTeam, TeamMembership.MembershipRole.MEMBER, TeamMembership.MembershipStatus.ACTIVE);
        createTeamMembership(eve, testTeam, TeamMembership.MembershipRole.MEMBER, TeamMembership.MembershipStatus.ACTIVE);

        // 设计团队成员
        createTeamMembership(bob, designTeam, TeamMembership.MembershipRole.OWNER, TeamMembership.MembershipStatus.ACTIVE);
        createTeamMembership(diana, designTeam, TeamMembership.MembershipRole.ADMIN, TeamMembership.MembershipStatus.ACTIVE);
        createTeamMembership(eve, designTeam, TeamMembership.MembershipRole.MEMBER, TeamMembership.MembershipStatus.ACTIVE);

        // 运营团队成员
        createTeamMembership(admin, opsTeam, TeamMembership.MembershipRole.OWNER, TeamMembership.MembershipStatus.ACTIVE);
        createTeamMembership(moderator, opsTeam, TeamMembership.MembershipRole.ADMIN, TeamMembership.MembershipStatus.ACTIVE);
        createTeamMembership(charlie, opsTeam, TeamMembership.MembershipRole.MEMBER, TeamMembership.MembershipStatus.ACTIVE);

        // 添加一些待处理的邀请
        createTeamMembership(eve, devTeam, TeamMembership.MembershipRole.MEMBER, TeamMembership.MembershipStatus.INVITED);
        createTeamMembership(charlie, designTeam, TeamMembership.MembershipRole.MEMBER, TeamMembership.MembershipStatus.INVITED);

        System.out.println("团队成员关系初始化完成：包含多种角色和状态的成员关系");
    }

    /**
     * 创建团队成员关系的辅助方法
     */
    private void createTeamMembership(User user, Team team, TeamMembership.MembershipRole role, TeamMembership.MembershipStatus status) {
        TeamMembership membership = new TeamMembership();
        membership.setUser(user);
        membership.setTeam(team);
        membership.setRole(role);
        membership.setStatus(status);
        membership.setJoinedAt(LocalDateTime.now());
        membership.setUpdatedAt(LocalDateTime.now());

        // 根据角色设置权限
        switch (role) {
            case OWNER:
                membership.setCanInvite(true);
                membership.setCanManageTeam(true);
                membership.setCanCreateTasks(true);
                membership.setCanAssignTasks(true);
                membership.setCanViewAllTasks(true);
                break;
            case ADMIN:
                membership.setCanInvite(true);
                membership.setCanManageTeam(true);
                membership.setCanCreateTasks(true);
                membership.setCanAssignTasks(true);
                membership.setCanViewAllTasks(true);
                break;
            case MEMBER:
                membership.setCanInvite(false);
                membership.setCanManageTeam(false);
                membership.setCanCreateTasks(true);
                membership.setCanAssignTasks(false);
                membership.setCanViewAllTasks(true);
                break;
            case VIEWER:
                membership.setCanInvite(false);
                membership.setCanManageTeam(false);
                membership.setCanCreateTasks(false);
                membership.setCanAssignTasks(false);
                membership.setCanViewAllTasks(true);
                break;
        }

        teamMembershipRepository.save(membership);
    }
}