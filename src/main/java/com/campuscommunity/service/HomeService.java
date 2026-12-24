package com.campuscommunity.service;

import com.campuscommunity.model.Category;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Data for the home page.
 *
 * TODO (posts module): everything here is EXAMPLE data. Replace the inside of each method with DAO calls.
 * Keep the same names (title, nickname, likeCount, ...), and home.jsp works without changes.
 * To hide "Active this week" or "Popular posts", return an empty list.
 */
public class HomeService {

    public static final int PAGE_SIZE = 10;

    private static final String[] CATEGORY_NAMES = {
        "Campus Life 校园生活", "Study 学习交流", "Clubs & Events 社团活动", "Sports 运动健身", "Food 美食分享",
        "Photography 摄影", "Music & Arts 音乐艺术", "Technology 科技", "Marketplace 二手交易", "Lost & Found 失物招领"
    };

    /** The real version already exists: CategoryService.listCategories(). */
    public List<Category> listCategories() {
        List<Category> categories = new ArrayList<>();
        for (int i = 0; i < CATEGORY_NAMES.length; i++) {
            Category category = new Category();
            category.setId((long) (i + 1));
            category.setName(CATEGORY_NAMES[i]);
            categories.add(category);
        }
        return categories;
    }

    /**
     * Newest posts first. Returns up to PAGE_SIZE + 1 posts, so the servlet knows if there is a next page.
     *
     * @param tab        "all", "following" (people the user follows) or "saved" (the user's favorites)
     * @param categoryId null means all categories
     * @param q          search words, or "" for no search
     */
    public List<Map<String, Object>> listPosts(String tab, Long categoryId, String q, int page) {
        String words = q.toLowerCase(Locale.ROOT);
        return examplePosts().stream()
                .filter(post -> !"following".equals(tab) || (boolean) post.get("followed"))
                .filter(post -> !"saved".equals(tab) || (boolean) post.get("saved"))
                .filter(post -> categoryId == null || categoryId.equals(post.get("categoryId")))
                .filter(post -> (post.get("title") + " " + post.get("content")).toLowerCase(Locale.ROOT).contains(words))
                .skip((long) (page - 1) * PAGE_SIZE)
                .limit(PAGE_SIZE + 1)
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> listPopularPosts() {
        return examplePosts().stream()
                .sorted(Comparator.comparing((Map<String, Object> post) -> (Integer) post.get("likeCount")).reversed())
                .limit(3)
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> listActiveStudents() {
        List<Map<String, Object>> students = new ArrayList<>();
        students.add(student(2, "Xiao Yu", 5));
        students.add(student(1, "Marco", 4));
        students.add(student(3, "Amina", 3));
        return students;
    }

    private static List<Map<String, Object>> examplePosts() {
        List<Map<String, Object>> posts = new ArrayList<>();
        posts.add(post(1, 4, "Lin", 6, 12, "Sunset at the lake after class today",
                "I only had my phone with me, but the sky was so pink that everyone stopped to take pictures. "
                + "Best time to go is around 5:30.", "/assets/images/example-sunset.svg", 48, 12));
        posts.add(post(2, 1, "Marco", 2, 65, "Anyone want to study for the Java exam together?",
                "I am booking a room in the library for Saturday afternoon. We can go through servlets and JDBC "
                + "and share notes. Beginners are welcome!", null, 31, 19));
        posts.add(post(3, 2, "Xiao Yu", 5, 190, "The new noodle window in Canteen 2 is so good",
                "Get the tomato beef noodles and ask for extra soup. The line is long at noon, "
                + "so go before 11:40 if you can.", "/assets/images/example-noodles.svg", 76, 24));
        posts.add(post(4, 3, "Amina", 3, 310, "Our dance club is looking for new members",
                "No experience needed. We practise every Tuesday and Thursday evening, and we have a show in spring.",
                null, 27, 8));
        posts.add(post(5, 5, "Chen", 10, 1500, "Found a blue water bottle in Building 3",
                "It was on the second floor near the stairs. Tell me what sticker is on it and I will bring it to you.",
                null, 9, 3));
        posts.get(0).put("followed", true);
        posts.get(3).put("saved", true);
        return posts;
    }

    private static Map<String, Object> post(long id, long userId, String nickname, int categoryId, int minutesAgo,
            String title, String content, String imageUrl, int likeCount, int commentCount) {
        Map<String, Object> post = new HashMap<>();
        post.put("id", id);
        post.put("userId", userId);
        post.put("nickname", nickname);
        post.put("categoryId", (long) categoryId);
        post.put("categoryName", CATEGORY_NAMES[categoryId - 1]);
        post.put("createdAt", new Date(System.currentTimeMillis() - minutesAgo * 60_000L));
        post.put("title", title);
        post.put("content", content);
        post.put("imageUrl", imageUrl); // For uploads: "/uploads/" + imagePath. Null when there is no picture.
        post.put("likeCount", likeCount);
        post.put("commentCount", commentCount);
        post.put("liked", false);
        post.put("saved", false);
        post.put("followed", false);
        return post;
    }

    private static Map<String, Object> student(long id, String nickname, int postCount) {
        Map<String, Object> student = new HashMap<>();
        student.put("id", id);
        student.put("nickname", nickname);
        student.put("postCount", postCount);
        student.put("followed", false);
        return student;
    }
}
