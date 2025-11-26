package kr.java.join.model.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceContext;
import kr.java.join.model.entity.Post;
import kr.java.join.model.entity.UserAccount;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserAccountRepository {

    // JPA를 직접적으로 다루기 위해 EntityManager 주입
    // @PersistenceContext : 영속성 컨텍스트를 주입하는 어노테이션
    // EntityManager : 엔티티를 관리하고 데이터베이스와 상호작용하는 데 사용되는 JPA의 핵심 인터페이스
//    @PersistenceContext
//    private EntityManager em; // factory에서 알아서 manager를 꺼내도록 하는 옵션
    private final EntityManagerFactory emf;

    public UserAccountRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    // UserAccount 저장
    // 생성
    public void save(UserAccount userAccount) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            if (userAccount.getAccountId() == null) { // 신규
                em.persist(userAccount); // 등록
            } else {
                em.merge(userAccount); // upsert -> [up]date + in[sert] (있으면 수정, 없으면 insert)
            }

            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("추가 실패");
        } finally {
            em.close();
        }
    }

    // UserAccount 전체 조회
    // 전체조회
    public List<UserAccount> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("select u from UserAccount u", UserAccount.class).getResultList();
        } catch (Exception e) {
            throw new RuntimeException("조회 실패");
        } finally {
            em.close();
        }
    }

    // 개별조회
    public UserAccount findById(long accountId) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.find(UserAccount.class, accountId);
        } catch (Exception e) {
            throw new RuntimeException("조회 실패");
        } finally {
            em.close();
        }
    }

//    // 추천 추가
//    public void addRecommend(long accountId, long postId) {
//        EntityManager em = emf.createEntityManager();
//        EntityTransaction tx = em.getTransaction();
//        try {
//            tx.begin();
//            UserAccount userAccount = em.find(UserAccount.class, accountId);
//            Post post = em.find(Post.class, postId);
//            userAccount.getRecommendPosts().add(post);
//            tx.commit();
//        } catch (Exception e) {
//            if (tx.isActive()) tx.rollback();
//            throw new RuntimeException("추천 추가 실패");
//        } finally {
//            em.close();
//        }
//    }

}
