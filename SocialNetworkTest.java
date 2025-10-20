/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.*;

import org.junit.Test;

public class SocialNetworkTest {

    /*
     * Testing strategy for guessFollowsGraph():
     *
     * Partitions:
     * - Tweet count: 0, 1, multiple
     * - Mentions: none, one, multiple
     * - Authorship: same author, different authors
     * - Case: mixed-case mentions
     *
     * Expected:
     * - User follows all mentioned users
     * - No-mention authors excluded
     * - Usernames treated case-insensitively
     */

    /*
     * Testing strategy for influencers():
     *
     * Partitions:
     * - Graph size: empty, one user, multiple users
     * - Follower count: none, one, many, tied
     * - Case sensitivity: mixed-case usernames
     *
     * Expected:
     * - Returns all distinct users sorted by follower count (descending)
     * - Ties allowed in any order, case-insensitive comparison
     */

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");

    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes @alyssa", d2);
    private static final Tweet tweet3 = new Tweet(3, "charlie", "@alyssa @bbitdiddle great work!", d2);
    private static final Tweet tweet4 = new Tweet(4, "alyssa", "hello @Bbitdiddle", d2);
    private static final Tweet tweet5 = new Tweet(5, "alyssa", "no mentions here", d2);

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    //1. No Tweets
    @Test
    public void testGuessFollowsGraphEmpty() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(new ArrayList<>());
        
        assertTrue("expected empty graph", followsGraph.isEmpty());
    }

    // 2. Tweets Without Mentions
    @Test
    public void testGuessFollowsGraphNoMentions() {
        List<Tweet> tweets = Arrays.asList(tweet1, tweet5);
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        assertTrue("expected empty graph because no mentions", followsGraph.isEmpty());
    }

    // 3. Single Mention
    @Test
    public void testGuessFollowsGraphSingleMention() {
        List<Tweet> tweets = Arrays.asList(tweet2);
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);

        assertTrue("graph should contain author", followsGraph.containsKey("bbitdiddle"));
        assertTrue("bbitdiddle should follow alyssa", followsGraph.get("bbitdiddle").contains("alyssa"));
    }

    // 4. Multiple Mentions in One Tweet
    @Test
    public void testGuessFollowsGraphMultipleMentions() {
        List<Tweet> tweets = Arrays.asList(tweet3);
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);

        assertTrue("graph should contain charlie", followsGraph.containsKey("charlie"));
        assertTrue("charlie should follow alyssa", followsGraph.get("charlie").contains("alyssa"));
        assertTrue("charlie should follow bbitdiddle", followsGraph.get("charlie").contains("bbitdiddle"));
    }

    // 5. Multiple Tweets by Same User
    @Test
    public void testGuessFollowsGraphMultipleTweetsSameUser() {
        List<Tweet> tweets = Arrays.asList(tweet4, tweet3);
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);

        assertTrue("graph should contain alyssa", followsGraph.containsKey("alyssa"));
        assertTrue("alyssa should follow bbitdiddle", followsGraph.get("alyssa").contains("bbitdiddle"));
    }

    // 6. Case Insensitivity in Mentions
    @Test
    public void testGuessFollowsGraphCaseInsensitive() {
        Tweet t = new Tweet(6, "Ernie", "hi @BERT and @bert", d1);
        List<Tweet> tweets = Arrays.asList(t);
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);

        assertTrue("ernie should follow bert (case insensitive)", followsGraph.get("ernie").contains("bert"));
        assertEquals("only one follower expected", 1, followsGraph.get("ernie").size());
    }

    @Test
    public void testInfluencersEmpty() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        List<String> influencers = SocialNetwork.influencers(followsGraph);

        assertTrue("expected empty list", influencers.isEmpty());
    }

    @Test
    public void testInfluencersSingleUserNoFollowers() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>());
        List<String> influencers = SocialNetwork.influencers(followsGraph);

        assertEquals("expected one user in list", 1, influencers.size());
        assertEquals("alice", influencers.get(0));
    }

    @Test
    public void testInfluencersSingleInfluencer() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("bob", new HashSet<>(Arrays.asList("alice")));
        followsGraph.put("charlie", new HashSet<>(Arrays.asList("alice")));

        List<String> influencers = SocialNetwork.influencers(followsGraph);

        assertEquals("alice should be first", "alice", influencers.get(0));
    }

    @Test
    public void testInfluencersMultipleInfluencers() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("bob", new HashSet<>(Arrays.asList("alice", "charlie")));
        followsGraph.put("david", new HashSet<>(Arrays.asList("charlie")));
        followsGraph.put("emma", new HashSet<>(Arrays.asList("bob")));

        List<String> influencers = SocialNetwork.influencers(followsGraph);

        assertEquals("charlie should be most influential", "charlie", influencers.get(0));
    }

    @Test
    public void testInfluencersTiedFollowers() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("x", new HashSet<>(Arrays.asList("a")));
        followsGraph.put("y", new HashSet<>(Arrays.asList("b")));

        List<String> influencers = SocialNetwork.influencers(followsGraph);

        assertTrue("a and b should both appear", influencers.containsAll(Arrays.asList("a", "b")));
        assertEquals("a and b should be first two (in any order)", 2, influencers.subList(0, 2).size());
    }

    @Test
    public void testInfluencersCaseInsensitive() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("Bob", new HashSet<>(Arrays.asList("ALICE")));
        followsGraph.put("charlie", new HashSet<>(Arrays.asList("alice")));

        List<String> influencers = SocialNetwork.influencers(followsGraph);

        assertEquals("alice should be top influencer (case-insensitive)", "alice", influencers.get(0));
    }

}
