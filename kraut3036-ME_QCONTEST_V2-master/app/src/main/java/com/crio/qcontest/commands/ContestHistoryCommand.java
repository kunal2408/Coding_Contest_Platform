package com.crio.qcontest.commands;

import java.util.List;
import java.util.stream.Collectors;


import com.crio.qcontest.entities.Contestant;
import com.crio.qcontest.entities.Question;
import com.crio.qcontest.services.ContestService;

public class ContestHistoryCommand implements ICommand {

    private final ContestService contestService;

    public ContestHistoryCommand(ContestService contestService) {
        this.contestService = contestService;
    }

    @Override
    public void invoke(List<String> tokens) {
        if (tokens == null || tokens.size() < 2) {
            throw new IllegalArgumentException("Invalid command. Usage: ContestHistory <contestId>");
        }

        Long contestId = Long.parseLong(tokens.get(1));
        List<Contestant> contestants = contestService.contestHistory(contestId);

        for (Contestant contestant : contestants) {
            System.out.println(contestant.getUser().getName() + " : " +
                    contestant.getTotalScore() + " " +
                    contestant.getSolvedQuestions().stream()
                              .map(q -> q.getId())
                              .collect(Collectors.toList())); // <-- fixed
        }
    }
    
}
