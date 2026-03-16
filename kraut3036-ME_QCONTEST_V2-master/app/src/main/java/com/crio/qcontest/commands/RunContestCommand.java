package com.crio.qcontest.commands;

import java.util.List;

import com.crio.qcontest.services.ContestService;

public class RunContestCommand implements ICommand {

    private final ContestService contestService;

    public RunContestCommand(ContestService contestService) {
        this.contestService = contestService;
    }

    @Override
    public void invoke(List<String> tokens) {
        if (tokens == null || tokens.size() < 3) {
            throw new IllegalArgumentException("Invalid command. Usage: RunContest <contestId> <contestCreatorId>");
        }

        Long contestId = Long.parseLong(tokens.get(1));
        Long contestCreatorId = Long.parseLong(tokens.get(2));

        contestService.runContest(contestId, contestCreatorId);
        System.out.println("Contest with id " + contestId + " executed successfully.");
    }
    
}
