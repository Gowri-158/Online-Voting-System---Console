import java.util.HashSet;
import java.util.Scanner;
import java.io.FileWriter;
import java.io.IOException;

class Candidate {
    private String name;
    private int votes;

    public Candidate(String name) {
        this.name = name;
        this.votes = 0;
    }

    public String getName() {
        return name;
    }

    public int getVotes() {
        return votes;
    }

    public void addVote() {
        votes++;
    }
}

class Voter {
    private String voterId;
    private String voterName;

    public Voter(String voterId, String voterName) {
        this.voterId = voterId;
        this.voterName = voterName;
    }

    public String getVoterId() {
        return voterId;
    }

    public String getVoterName() {
        return voterName;
    }
}

abstract class Election {
    protected Candidate[] candidates;
    protected HashSet<String> votedVoters;

    public Election(Candidate[] candidates) {
        this.candidates = candidates;
        this.votedVoters = new HashSet<>();
    }

    public void showCandidates() {
        System.out.println("\nAvailable Candidates:");
        for (int i = 0; i < candidates.length; i++) {
            System.out.println((i + 1) + ". " + candidates[i].getName());
        }
    }

    protected boolean validateVoter(Voter voter) {
        String id = voter.getVoterId();

        if (votedVoters.contains(id)) {
            return false;
        }

        votedVoters.add(id);
        return true;
    }

    public abstract void castVote(int choice, Voter voter);
    public abstract void viewResults();
    public abstract void viewWinner();
    public abstract void saveResultsToFile();
}

class OnlineElection extends Election {

    public OnlineElection(Candidate[] candidates) {
        super(candidates);
    }

    public void castVote(int choice, Voter voter) {
        if (!validateVoter(voter)) {
            System.out.println("Vote rejected: Already voted.");
            return;
        }

        if (choice >= 1 && choice <= candidates.length) {
            candidates[choice - 1].addVote();
            System.out.println("Vote successfully cast by " +
                    voter.getVoterName() + " for " +
                    candidates[choice - 1].getName());
        } else {
            System.out.println("Invalid candidate selection.");
        }
    }

    public void viewResults() {
        System.out.println("\n----- CURRENT RESULTS -----");
        for (Candidate c : candidates) {
            System.out.println(c.getName() + " : " + c.getVotes() + " votes");
        }
    }

    public void viewWinner() {
        int maxVotes = -1;

        for (Candidate c : candidates) {
            if (c.getVotes() > maxVotes) {
                maxVotes = c.getVotes();
            }
        }

        if (maxVotes <= 0) {
            System.out.println("No votes cast yet.");
            return;
        }

        int tieCount = 0;
        for (Candidate c : candidates) {
            if (c.getVotes() == maxVotes) {
                tieCount++;
            }
        }

        if (tieCount > 1) {
            System.out.println("Election Result: TIE");
            System.out.println("Candidates with same vote count:");

            for (Candidate c : candidates) {
                if (c.getVotes() == maxVotes) {
                    System.out.println(c.getName() + " : " +
                            c.getVotes() + " votes");
                }
            }
        } else {
            for (Candidate c : candidates) {
                if (c.getVotes() == maxVotes) {
                    System.out.println("Winner: " + c.getName());
                    System.out.println("Winning Votes: " + maxVotes);
                    break;
                }
            }
        }
    }

    public void saveResultsToFile() {
        try {
            FileWriter writer = new FileWriter("VotingResults.txt");

            writer.write("ONLINE VOTING RESULTS\n");
            writer.write("----------------------\n");

            for (Candidate c : candidates) {
                writer.write(c.getName() + " : " +
                        c.getVotes() + " votes\n");
            }

            writer.close();
            System.out.println("Results saved to file successfully.");

        } catch (IOException e) {
            System.out.println("Error writing file: " + e.getMessage());
        }
    }
}

public class OnlineVotingSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Candidate[] candidates = {
            new Candidate("Narendra Modi"),
            new Candidate("Rahul Gandhi"),
            new Candidate("Arvind Kejriwal")
        };

        Election election = new OnlineElection(candidates);

        while (true) {
            try {
                System.out.println("\n========== ONLINE VOTING SYSTEM ==========");
                System.out.println("1. Cast Vote");
                System.out.println("2. View Results");
                System.out.println("3. View Winner / Tie");
                System.out.println("4. Save Results to File");
                System.out.println("5. Exit");
                System.out.print("Enter your choice: ");

                int choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        System.out.print("Enter Voter ID: ");
                        String id = sc.next();

                        System.out.print("Enter Voter Name: ");
                        String name = sc.next();

                        Voter voter = new Voter(id, name);

                        election.showCandidates();
                        System.out.print("Select candidate number: ");
                        int voteChoice = sc.nextInt();

                        election.castVote(voteChoice, voter);
                        break;

                    case 2:
                        election.viewResults();
                        break;

                    case 3:
                        election.viewWinner();
                        break;

                    case 4:
                        election.saveResultsToFile();
                        break;

                    case 5:
                        System.out.println("Thank you for using Online Voting System.");
                        sc.close();
                        return;

                    default:
                        System.out.println("Invalid choice. Try again.");
                }

            } catch (Exception e) {
                System.out.println("Invalid input! Please enter correct values.");
                sc.nextLine();
            }
        }
    }
}
