# JPA 연관관계 설명

이 문서는 `UserAccount`, `UserProfile`, `Post` 엔티티를 예시로 JPA의 연관관계에 대해 설명합니다.

## 1. JPA 연관관계란?

객체 지향 프로그래밍에서는 객체 간의 관계(예: `User`가 `Post`를 여러 개 가짐)를 참조로 표현합니다. 반면, 관계형 데이터베이스에서는 테이블 간의 관계를 외래 키(Foreign Key)로 표현합니다.

**JPA 연관관계 매핑**은 이러한 객체 간의 참조 관계와 테이블 간의 외래 키 관계를 연결해주는 다리 역할을 합니다. 이를 통해 개발자는 SQL 중심이 아닌 객체 중심으로 프로그래밍할 수 있게 됩니다.

## 2. 연관관계의 주인 (Owner)

JPA에서는 두 객체 연관관계 중 하나를 **연관관계의 주인(Owner)**으로 정해야 합니다.

- **주인만이** 데이터베이스의 외래 키(FK)를 관리(등록, 수정, 삭제)할 수 있습니다.
- 주인이 아닌 쪽은 오직 읽기만 가능합니다.
- 주인은 `@JoinColumn` 어노테이션을 사용하여 FK를 직접 관리합니다.
- 주인이 아닌 쪽은 `@OneToOne(mappedBy = ...)` 또는 `@OneToMany(mappedBy = ...)`의 `mappedBy` 속성을 사용하여 "나는 주인이 아니다"라고 명시해야 합니다. `mappedBy`의 값은 연관관계 주인의 필드 이름입니다.

> **Tip!** 외래 키(FK)가 있는 곳을 주인으로 정하면 이해하기 쉽습니다.

---

## 3. 일대일 (1:1) 관계: `UserAccount` ↔ `UserProfile`

한 명의 유저는 하나의 프로필만 가질 수 있습니다.

### SQL로 비교하기

`user_account` 테이블이 `profile_id`라는 외래 키를 가집니다.

```sql
CREATE TABLE user_profile (
    profile_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nickname VARCHAR(20)
);

CREATE TABLE user_account (
    account_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    profile_id BIGINT,
    FOREIGN KEY (profile_id) REFERENCES user_profile(profile_id)
);
```

### 코드 분석

#### `UserAccount.java` (연관관계의 주인)

```java
@Entity
public class UserAccount {
    // ...

    @OneToOne(fetch = FetchType.EAGER) // 1:1 관계 명시
    @JoinColumn(name = "profile_id")   // 관리할 FK 컬럼명 지정
    private UserProfile profile;
}
```

- `@OneToOne`: 일대일 관계임을 나타냅니다.
- `@JoinColumn(name = "profile_id")`: `user_account` 테이블에 `profile_id`라는 이름의 FK를 생성하고, 이를 통해 `UserProfile`과 관계를 맺습니다. 이 어노테이션이 있으므로 `UserAccount`가 연관관계의 **주인**이 됩니다.

#### `UserProfile.java` (주인이 아님)

```java
@Entity
public class UserProfile {
    // ...

    @OneToOne(mappedBy = "profile", fetch = FetchType.EAGER)
    private UserAccount userAccount;
}
```

- `mappedBy = "profile"`: 이 관계는 `UserAccount` 엔티티의 `profile` 필드에 의해 관리된다는 의미입니다. 즉, `UserProfile`은 연관관계의 주인이 아니며, `userAccount` 필드를 통해 `UserAccount`를 읽어올 수만 있습니다.

> **FetchType (로딩 전략)**
> - `EAGER` (즉시 로딩): 엔티티를 조회할 때 연관된 엔티티도 함께 조회합니다. (예: `UserAccount` 조회 시 `UserProfile`도 즉시 DB에서 가져옴)
> - `LAZY` (지연 로딩): 연관된 엔티티를 실제로 사용할 때 조회합니다. (예: `userAccount.getProfile()` 호출 시점에 `UserProfile`을 DB에서 가져옴)
>
> **성능을 위해 가급적 `LAZY`(지연 로딩)를 사용하는 것이 권장됩니다.**

---

## 4. 일대다 (1:N) 관계: `UserAccount` ↔ `Post`

한 명의 유저는 여러 개의 게시글을 작성할 수 있습니다.

### SQL로 비교하기

`posts` 테이블이 `account_id`라는 외래 키를 가집니다. '다(N)' 쪽인 `posts` 테이블에 FK가 있는 것이 일반적입니다.

```sql
CREATE TABLE user_account (
    account_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    -- ...
);

CREATE TABLE posts (
    post_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    content VARCHAR(2000) NOT NULL,
    account_id BIGINT NOT NULL,
    FOREIGN KEY (account_id) REFERENCES user_account(account_id)
);
```

### 코드 분석

#### `Post.java` (연관관계의 주인, 'N'쪽)

```java
@Entity
public class Post {
    // ...

    @ManyToOne // N:1 관계 명시
    @JoinColumn(name = "account_id", nullable = false) // 관리할 FK 컬럼명 지정
    private UserAccount userAccount;
}
```

- `@ManyToOne`: 다대일 관계임을 나타냅니다. (`Post`가 'N', `UserAccount`가 '1')
- `@JoinColumn(name = "account_id")`: `posts` 테이블에 `account_id`라는 FK를 생성합니다. 따라서 `Post`가 연관관계의 **주인**이 됩니다. 1:N 관계에서는 이처럼 'N'쪽이 주인이 되는 것이 일반적이고 효율적입니다.

#### `UserAccount.java` (주인이 아님, '1'쪽)

```java
@Entity
public class UserAccount {
    // ...

    @OneToMany(mappedBy = "userAccount",
               cascade = CascadeType.ALL,
               orphanRemoval = true,
               fetch = FetchType.LAZY)
    private List<Post> posts = new ArrayList<>();

    // 연관관계 편의 메서드
    public void addPost(Post post) {
        posts.add(post);
        post.setUserAccount(this);
    }
}
```

- `mappedBy = "userAccount"`: 이 관계는 `Post` 엔티티의 `userAccount` 필드에 의해 관리됨을 의미합니다. `UserAccount`는 주인이 아닙니다.
- `fetch = FetchType.LAZY`: **필수!** 1:N 관계에서는 즉시 로딩(`EAGER`)을 사용하면 `UserAccount`를 조회할 때마다 연관된 모든 `Post`를 불러오는 "N+1 문제"가 발생하여 성능 저하의 주된 원인이 됩니다.
- `cascade = CascadeType.ALL`: 영속성 전이. `UserAccount`에 대한 변경(저장, 삭제 등)이 `posts` 리스트에 있는 `Post` 객체에도 그대로 전파됩니다. 예를 들어, `UserAccount`를 저장하면 연관된 `Post`들도 함께 저장됩니다.
- `orphanRemoval = true`: 고아 객체 제거. `posts` 리스트에서 특정 `Post`를 제거하면(`user.getPosts().remove(...)`), 해당 `Post`는 데이터베이스에서도 삭제됩니다.
- **연관관계 편의 메서드 (`addPost`)**: `posts.add(post)`로 `UserAccount`의 리스트에 `Post`를 추가하는 동시에, `post.setUserAccount(this)`로 `Post` 객체에도 `UserAccount`를 설정해줍니다. 이렇게 양쪽의 관계를 한 번에 설정해주면 객체 상태의 불일치를 막을 수 있어 권장되는 방식입니다.

---

## 5. 다대다 (M:N) 관계: `UserAccount` ↔ `Post` (게시글 추천)

한 명의 유저가 여러 게시글을 추천할 수 있고, 하나의 게시글은 여러 유저에게 추천받을 수 있습니다.

관계형 데이터베이스에서는 M:N 관계를 직접 표현할 수 없으므로, 두 테이블의 기본 키를 외래 키로 갖는 **연결 테이블(조인 테이블)**을 만들어 1:N, N:1 관계로 풀어내야 합니다.

JPA에서는 M:N 관계를 매핑하는 두 가지 방법이 있습니다.

### 방법 1: `@ManyToMany` 사용 (권장하지 않음)

JPA가 연결 테이블을 자동으로 생성하고 관리해주는 편리한 방법입니다.

#### SQL로 비교하기

`recommend`라는 연결 테이블이 `account_id`와 `post_id`를 FK로 가집니다.

```sql
CREATE TABLE recommend (
    account_id BIGINT NOT NULL,
    post_id BIGINT NOT NULL,
    PRIMARY KEY (account_id, post_id),
    FOREIGN KEY (account_id) REFERENCES user_account(account_id),
    FOREIGN KEY (post_id) REFERENCES posts(post_id)
);
```

#### 코드 분석 (`UserAccount.java`)

```java
@Entity
public class UserAccount {
    // ...

    @ManyToMany
    @JoinTable(
            name = "recommend", // 연결 테이블 이름
            joinColumns = @JoinColumn(name = "account_id"),      // 현재 엔티티(UserAccount)를 참조하는 FK
            inverseJoinColumns = @JoinColumn(name = "post_id") // 반대쪽 엔티티(Post)를 참조하는 FK
    )
    private List<Post> recommendPosts = new ArrayList<>();
}
```

- `@ManyToMany`: 다대다 관계임을 나타냅니다.
- `@JoinTable`: 연결 테이블에 대한 정보를 지정합니다.
- **단점**: `@ManyToMany`는 매우 편리하지만, 연결 테이블에 추가적인 컬럼(예: 추천일자 `recommended_at`)을 가질 수 없고, 세밀한 쿼리 작성이 어렵습니다. 따라서 **실무에서는 거의 사용하지 않습니다.**

### 방법 2: 연결 엔티티 사용 (권장)

연결 테이블(`recommend`)을 별도의 엔티티(`Recommend`)로 승격시켜 M:N 관계를 두 개의 1:N 관계로 풀어내는 방식입니다.

- `UserAccount` ↔ `Recommend` (1:N)
- `Post` ↔ `Recommend` (1:N)

#### SQL로 비교하기

`recommend` 테이블에 고유한 PK(`recommend_id`)가 생기고, `account_id`와 `post_id`는 FK가 됩니다.

```sql
CREATE TABLE recommend (
    recommend_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id BIGINT NOT NULL,
    post_id BIGINT NOT NULL,
    -- 추가 컬럼(예: 추천일자)을 여기에 넣을 수 있습니다.
    -- recommended_at DATETIME,
    FOREIGN KEY (account_id) REFERENCES user_account(account_id),
    FOREIGN KEY (post_id) REFERENCES posts(post_id)
);
```

#### 코드 분석

##### `Recommend.java` (연결 엔티티)

```java
@Entity
public class Recommend {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long recommendId;

    @ManyToOne
    @JoinColumn(name = "account_id")
    private UserAccount userAccount; // 추천한 유저

    @ManyToOne
    @JoinColumn(name = "post_id")
    private Post post; // 추천된 게시글
}
```

- `Recommend` 엔티티는 `UserAccount`와 `Post`에 대해 각각 N:1 관계를 맺습니다.
- 이제 `Recommend` 엔티티는 하나의 독립된 엔티티이므로, 추천일자와 같은 추가적인 필드를 자유롭게 가질 수 있습니다.

##### `UserAccount.java`와 `Post.java` (수정)

이제 `UserAccount`와 `Post`는 각각 `Recommend`와 1:N 관계를 맺습니다.

```java
// UserAccount.java
@OneToMany(mappedBy = "userAccount")
private List<Recommend> recommends = new ArrayList<>();

// Post.java
@OneToMany(mappedBy = "post")
private List<Recommend> recommends = new ArrayList<>();
```

- **장점**: 이 방식은 연결 테이블을 직접 엔티티로 관리하므로, 확장성이 좋고(컬럼 추가 용이), 명시적이라 이해하기 쉽습니다. **따라서 실무에서는 항상 이 방식을 사용해야 합니다.**

## 최종 요약

| 구분 | 연관관계의 주인 (Owner) | 주인이 아닌 쪽 (MappedBy) |
|---|---|---|
| **역할** | 외래 키(FK) 관리 (쓰기, 수정) | 읽기 전용 |
| **어노테이션** | `@JoinColumn` | `mappedBy` 속성 사용 |
| **1:1 예시** | `UserAccount` | `UserProfile` |
| **1:N 예시** | `Post` ('N' 쪽) | `UserAccount` ('1' 쪽) |
| **M:N 예시** | **연결 엔티티(`Recommend`)를 만들어 1:N, N:1 관계로 해결하는 것을 권장** | |
