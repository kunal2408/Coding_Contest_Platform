package com.crio.qcontest.services;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import com.crio.qcontest.entities.Contest;
import com.crio.qcontest.entities.Contestant;
import com.crio.qcontest.entities.DifficultyLevel;
import com.crio.qcontest.entities.Question;
import com.crio.qcontest.entities.User;
import com.crio.qcontest.repositories.IContestRepository;
import com.crio.qcontest.repositories.IContestantRepository;
import com.crio.qcontest.repositories.IQuestionRepository;
import com.crio.qcontest.repositories.IUserRepository;

public class ContestService {
    private final IContestantRepository contestantRepository;
    private final IContestRepository contestRepository;
    private final IQuestionRepository questionRepository;
    private final IUserRepository userRepository;

    public ContestService(IContestantRepository contestantRepository, IContestRepository contestRepository,
            IQuestionRepository questionRepository, IUserRepository userRepository) {
        this.contestantRepository = contestantRepository;
        this.contestRepository = contestRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
    }

    public Contest createContest(String name, DifficultyLevel level, Long userId, Integer numOfQuestions) {
        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User with an id: " + userId + " not found!"));

        List<Question> availableQuestions = questionRepository.findByDifficultyLevel(level);
        if (availableQuestions == null) {
            availableQuestions = Collections.emptyList();
        }

        if (numOfQuestions > availableQuestions.size()) {
            throw new RuntimeException("Requested number of questions: " + numOfQuestions + " cannot be fulfilled!");
        }

        List<Question> selectedQuestions;
        if (numOfQuestions == 0) {
            selectedQuestions = new ArrayList<>();
        } else if (numOfQuestions.equals(availableQuestions.size())) {
            selectedQuestions = new ArrayList<>(availableQuestions);
        } else {
            selectedQuestions = pickRandomQuestions(availableQuestions, numOfQuestions);
        }

        Contest toSave = new Contest(name, level, creator, selectedQuestions);
        return contestRepository.save(toSave);
    }

    private List<Question> pickRandomQuestions(List<Question> questionList, Integer numQuestions) {
        if (questionList == null || questionList.isEmpty() || numQuestions == 0) {
            return new ArrayList<>();
        }
        if (numQuestions >= questionList.size()) {
            return new ArrayList<>(questionList);
        }

        Random rand = new Random();
        List<Question> tempList = new ArrayList<>();
        while (tempList.size() < numQuestions) {
            int randomIndex = rand.nextInt(questionList.size());
            Question q = questionList.get(randomIndex);
            if (!tempList.contains(q)) {
                tempList.add(q);
            }
        }
        return tempList;
    }

    public List<Contest> listContests(DifficultyLevel level) {
        if (level == null) {
            return contestRepository.findAll();
        }
        return contestRepository.findByDifficultyLevel(level);
    }

    public Contestant attendContest(Long contestId, Long userId) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new RuntimeException("Contest with an id " + contestId + " not found!"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User with an id " + userId + " not found!"));

        if (contestantRepository.exists(contestId, userId)) {
            return contestantRepository.findById(contestId, userId).get();
        }

        Contestant contestant = new Contestant(user, contest);
        return contestantRepository.save(contestant);
    }

    public Boolean withdrawContest(Long contestId, Long userId) {
        if (!contestantRepository.exists(contestId, userId)) {
            throw new RuntimeException("Contestant not found!");
        }
        contestantRepository.deleteById(contestId, userId);
        return true;
    }

    public void runContest(Long contestId, Long userId) {
        Contest contest = contestRepository.findById(contestId).orElseThrow(() -> new RuntimeException("Contest with an id " + contestId + " not found!"));
        if (!contest.getCreator().getId().equals(userId)) {
            throw new RuntimeException("Only the contest creator can run the contest!");
        }

        List<Contestant> contestantList = contestantRepository.findByContestId(contestId);
        contestantList.forEach((contestant) -> {
            List<Question> solvedQuestionsList = pickRandomQuestions(contest.getQuestions(), getRandomNumberInRange(0, contest.getQuestions().size()));
            solvedQuestionsList.forEach((question) -> {
                contestant.addQuestion(question);
            });
            User user = contestant.getUser();
            int newScore = contestant.getTotalScore() + user.getScore() - contest.getLevel().getWeight();
            user.setScore(newScore);
        });
    }

    private int getRandomNumberInRange(int min, int max) {
        Random r = new Random();
        return r.ints(min, (max + 1)).findFirst().getAsInt();
    }

    public List<Contestant> contestHistory(Long contestId) {
        contestRepository.findById(contestId)
                .orElseThrow(() -> new RuntimeException("Contest with an id " + contestId + " not found!"));

        List<Contestant> contestants = contestantRepository.findByContestId(contestId);
        if (contestants == null) {
            return new ArrayList<>();
        }

        return contestants.stream()
                .sorted((c1, c2) -> Integer.compare(c2.getTotalScore(), c1.getTotalScore()))
                .collect(Collectors.toList());
    }
}
