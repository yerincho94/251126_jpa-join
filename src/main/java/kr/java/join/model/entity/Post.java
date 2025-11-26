package kr.java.join.model.entity;

import jakarta.persistence.*;

@Entity
// N : 1 매핑
@Table(name = "posts")
public class Post {

    @Id
    @Column(name = "post_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long postId;

    @Column(nullable = false, length = 2000)
    private String content;

    /**
     * N:1 관계 - 연관관계의 주인
     * 실제 FK를 관리하는 쪽
     */
    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false) // post가 fk
    private UserAccount userAccount;

    protected Post() {}

    public Post(String content, UserAccount userAccount) {
        this.content = content;
        this.userAccount = userAccount;
    }

    // Getter, Setter
    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public UserAccount getUserAccount() {
        return userAccount;
    }

    public void setUserAccount(UserAccount userAccount) {
        this.userAccount = userAccount;
    }
}
