import java.util.*;

class Candidate {
    int id;
    String name;
    List<String> skills;

    Candidate(int id, String name, List<String> skills) {
        this.id = id;
        this.name = name;
        this.skills = skills;
    }
}

class Job {
    int id;
    String title;
    List<String> requiredSkills;

    Job(int id, String title, List<String> requiredSkills) {
        this.id = id;
        this.title = title;
        this.requiredSkills = requiredSkills;
    }
}

class Application {
    int candidateId;
    int jobId;
    double matchScore;
    List<String> missingSkills;

    Application(int candidateId, int jobId, double matchScore, List<String> missingSkills) {
        this.candidateId = candidateId;
        this.jobId = jobId;
        this.matchScore = matchScore;
        this.missingSkills = missingSkills;
    }
}

class MatchingService {
    public static double calculateScore(List<String> req, List<String> cand) {
        int match = 0;
        for (String skill : req) {
            if (cand.contains(skill)) match++;
        }
        return (double) match / req.size() * 100;
    }

    public static List<String> missingSkills(List<String> req, List<String> cand) {
        List<String> missing = new ArrayList<>();
        for (String skill : req) {
            if (!cand.contains(skill)) missing.add(skill);
        }
        return missing;
    }
}

public class Main {
    static Scanner sc = new Scanner(System.in);
    static List<Candidate> candidates = new ArrayList<>();
    static List<Job> jobs = new ArrayList<>();
    static List<Application> applications = new ArrayList<>();

    static int candidateId = 1;
    static int jobId = 1;

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n1. Add Job\n2. Add Candidate\n3. Apply\n4. View Applications\n5. Exit");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> addJob();
                case 2 -> addCandidate();
                case 3 -> apply();
                case 4 -> viewApplications();
                case 5 -> System.exit(0);
                default -> System.out.println("Invalid choice");
            }
        }
    }

    static void addJob() {
        System.out.print("Enter Job Title: ");
        String title = sc.nextLine();

        System.out.print("Enter skills (comma separated): ");
        List<String> skills = Arrays.asList(sc.nextLine().split(","));

        jobs.add(new Job(jobId++, title, skills));
        System.out.println("Job added!");
    }

    static void addCandidate() {
        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter skills (comma separated): ");
        List<String> skills = Arrays.asList(sc.nextLine().split(","));

        candidates.add(new Candidate(candidateId++, name, skills));
        System.out.println("Candidate added!");
    }

    static void apply() {
        System.out.print("Enter Candidate ID: ");
        int cid = sc.nextInt();

        System.out.print("Enter Job ID: ");
        int jid = sc.nextInt();

        Candidate c = candidates.stream().filter(x -> x.id == cid).findFirst().orElse(null);
        Job j = jobs.stream().filter(x -> x.id == jid).findFirst().orElse(null);

        if (c == null || j == null) {
            System.out.println("Invalid IDs!");
            return;
        }

        double score = MatchingService.calculateScore(j.requiredSkills, c.skills);
        List<String> missing = MatchingService.missingSkills(j.requiredSkills, c.skills);

        applications.add(new Application(cid, jid, score, missing));

        System.out.println("Match Score: " + score + "%");
        System.out.println("Missing Skills: " + missing);
    }

    static void viewApplications() {
        for (Application a : applications) {
            System.out.println("Candidate " + a.candidateId + " -> Job " + a.jobId);
            System.out.println("Score: " + a.matchScore);
            System.out.println("Missing: " + a.missingSkills);
            System.out.println("----------------------");
        }
    }
}