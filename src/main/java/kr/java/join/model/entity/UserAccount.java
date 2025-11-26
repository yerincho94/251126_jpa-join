package kr.java.join.model.entity;

import jakarta.persistence.*;
import org.springframework.context.annotation.Profile;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_account")
public class UserAccount {

    @Id
    @Column(name = "account_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY) // AUTO_INCREMENT
    private Long accountId;

    @Column(nullable = false, unique = true)
    String username;

    // 기본생성자만 필요할 시에는 별도로 만들어주지 않아도 된다!

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    // 1:1매핑과 관련된..
    // UserAccount가 연관관계의 주인 (FK를 가진 쪽)
    // LAZY 로딩 사용 (필요할 때만 Profile 조회)
//    @OneToOne(fetch = FetchType.LAZY) // 1:1 단방향 매핑 (FK를 가질 입장에서 작성)
    @OneToOne(fetch = FetchType.EAGER) // 1:1 단방향 매핑 (FK를 가질 입장에서 작성)
    @JoinColumn(name = "profile_id") // FK 컬럼명 지정
    private UserProfile profile;

    public UserProfile getProfile() {
        return profile;
    }

    public void setProfile(UserProfile profile) {
        this.profile = profile;
    }

    /**
     * 1:N 관계 - 역방향 참조
     * - mappedBy: Post 엔티티의 user 필드에 의해 관리됨
     * - cascade: 영속성 전이 (UserAccount 저장 시 Post도 함께 저장)
     * - orphanRemoval: 고아 객체 제거 (관계가 끊긴 Post 자동 삭제)
     * - fetch = LAZY: 지연 로딩 (필수!)
     */
    @OneToMany(mappedBy = "userAccount",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private List<Post> posts = new ArrayList<>();

    public List<Post> getPosts() {
        return posts;
    }

    public void setPosts(List<Post> posts) {
        this.posts = posts;
    }

    // 연관관계 편의 메서드
    public void addPost(Post post) {
        posts.add(post);
        post.setUserAccount(this);
    }

    /**
     * M:N 관계 - 중간 테이블 자동 생성
     * - 중간 테이블 이름: recommend
     * - 조인 컬럼: account_id
     * - 역방향 조인 컬럼: post_id
     *
     * 주의: 실무에서는 권장하지 않음
     * 이유: 중간 테이블에 추가 컬럼을 넣을 수 없음
     */
    @ManyToMany
    @JoinTable(
            name = "recommend", // 중계/중간 테이블
            joinColumns = @JoinColumn(name = "account_id"), // 내 pk
            inverseJoinColumns = @JoinColumn(name = "post_id") // 상대 테이블 pk
    )
    private List<Post> recommendPosts = new ArrayList<>();

    public List<Post> getRecommendPosts() {
        return recommendPosts;
    }

    public void setRecommendPosts(List<Post> recommendPosts) {
        this.recommendPosts = recommendPosts;
    }
}
