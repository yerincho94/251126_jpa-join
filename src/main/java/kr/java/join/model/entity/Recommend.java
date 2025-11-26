package kr.java.join.model.entity;

import jakarta.persistence.*;

/**
 * M:N을 1:N + N:1로 풀어내기
 */
@Entity
@Table(name = "recommend")
public class Recommend {
    @Id
    @Column(name = "recommend_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long recommendId;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    private UserAccount userAccount;

    @ManyToOne
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    protected  Recommend() {}
    public Recommend(UserAccount userAccount, Post post) {
        this.userAccount = userAccount;
        this.post = post;
    }

    // Getter, Setter
    public Long getRecommendId() {
        return recommendId;
    }

    public void setRecommendId(Long recommendId) {
        this.recommendId = recommendId;
    }

    public UserAccount getUserAccount() {
        return userAccount;
    }

    public void setUserAccount(UserAccount userAccount) {
        this.userAccount = userAccount;
    }

    public Post getPost() {
        return post;
    }

    public void setPost(Post post) {
        this.post = post;
    }
}
