import java.util.*;
import java.io.*;

// ===================== INTERFACE =====================

interface Matchable {
    double calculateScore(List<String> required, List<String> candidate);
}

// ===================== ABSTRACT BASE CLASS =====================
abstract class User {
    int id;
    String name;

    User(int id, String name) {
        this.id = id;
        this.name = name;
    }

    abstract String getRole();
}

// ===================== MODELS =====================
class Candidate extends User {
    List<String> skills;

    Candidate(int id, String name, List<String> skills) {
        super(id, name);
        this.skills = normalize(skills);
    }

    @Override
    String getRole() {
        return "Candidate";
    }

    static List<String> normalize(List<String> skills) {
        List<String> list = new ArrayList<>();
        for (String s : skills) {
            if (!s.trim().isEmpty())
                list.add(s.trim().toLowerCase());
        }
        return list;
    }
}

class Job {
    int id;
    String title;
    List<String> requiredSkills;

    Job(int id, String title, List<String> requiredSkills) {
        this.id = id;
        this.title = title;
        this.requiredSkills = Candidate.normalize(requiredSkills);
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

// ===================== SERVICE =====================
class MatchingService implements Matchable {

    @Override
    public double calculateScore(List<String> required, List<String> candidate) {
        if (required.isEmpty()) return 0;
        int match = 0;
        for (String skill : required) {
            if (candidate.contains(skill)) match++;
        }
        return (double) match / required.size() * 100;
    }

    public List<String> missingSkills(List<String> required, List<String> candidate) {
        List<String> missing = new ArrayList<>();
        for (String skill : required) {
            if (!candidate.contains(skill)) missing.add(skill);
        }
        return missing;
    }
}

// ===================== MAIN SYSTEM =====================
public class Main {
    static Scanner sc = new Scanner(System.in);

    static List<Candidate> candidates = new ArrayList<>();
    static List<Job> jobs = new ArrayList<>();
    static List<Application> applications = new ArrayList<>();

    static int candidateId = 1;
    static int jobId = 1;

    static MatchingService matcher = new MatchingService();

    public static void main(String[] args) {
        loadCandidates();
        loadJobs();
        loadApplications();

        while (true) {
            System.out.println("\n===== SKILLMATCH ATS =====");
            System.out.println("1. Recruiter Portal");
            System.out.println("2. Candidate Portal");
            System.out.println("3. Exit");

            int choice = getIntInput();
            switch (choice) {
                case 1 -> recruiterMenu();
                case 2 -> candidateMenu();
                case 3 -> {
                    System.out.println("Goodbye!");
                    System.exit(0);
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // ===================== SAFE INPUT =====================
    static int getIntInput() {
        while (true) {
            try {
                int val = sc.nextInt();
                sc.nextLine();
                return val;
            } catch (InputMismatchException e) {
                System.out.print("Enter a valid number: ");
                sc.nextLine();
            }
        }
    }

    static String getNonEmptyString(String msg) {
        while (true) {
            System.out.print(msg);
            String input = sc.nextLine().trim();
            if (!input.isEmpty()) return input;
            System.out.println("Input cannot be empty. Try again.");
        }
    }

    // ===================== MENUS =====================
    static void recruiterMenu() {
        while (true) {
            System.out.println("\n--- Recruiter Menu ---");
            System.out.println("1. Add Job");
            System.out.println("2. View Jobs");
            System.out.println("3. Edit Job");
            System.out.println("4. Delete Job");
            System.out.println("5. View Applications for a Job");
            System.out.println("6. Back");

            int choice = getIntInput();
            switch (choice) {
                case 1 -> addJob();
                case 2 -> viewJobs();
                case 3 -> editJob();
                case 4 -> deleteJob();
                case 5 -> viewSortedApplications();
                case 6 -> { return; }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    static void candidateMenu() {
        while (true) {
            System.out.println("\n--- Candidate Menu ---");
            System.out.println("1. Register");
            System.out.println("2. View My Profile");
            System.out.println("3. Edit My Skills");
            System.out.println("4. View Jobs");
            System.out.println("5. Apply for a Job");
            System.out.println("6. View My Applications");
            System.out.println("7. Back");

            int choice = getIntInput();
            switch (choice) {
                case 1 -> addCandidate();
                case 2 -> viewCandidateProfile();
                case 3 -> editCandidateSkills();
                case 4 -> viewJobs();
                case 5 -> apply();
                case 6 -> viewMyApplications();
                case 7 -> { return; }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // ===================== JOB FUNCTIONS =====================
    static void addJob() {
        String title = getNonEmptyString("Enter Job Title: ");
        System.out.print("Enter required skills (comma separated): ");
        List<String> skills = Arrays.asList(sc.nextLine().split(","));

        jobs.add(new Job(jobId++, title, skills));
        saveJobs();
        System.out.println("Job added successfully!");
    }

    static void viewJobs() {
        if (jobs.isEmpty()) {
            System.out.println("No jobs available.");
            return;
        }
        System.out.println("\n--- Job Listings ---");
        for (Job j : jobs) {
            System.out.println("ID: " + j.id
                    + " | Title: " + j.title
                    + " | Required Skills: " + j.requiredSkills);
        }
    }

    static void editJob() {
        System.out.print("Enter Job ID to edit: ");
        int id = getIntInput();

        Job job = findJob(id);
        if (job == null) {
            System.out.println("Job ID not found!");
            return;
        }

        System.out.println("Current Title: " + job.title);
        String newTitle = getNonEmptyString("Enter new title (or same to keep): ");
        job.title = newTitle;

        System.out.println("Current Skills: " + job.requiredSkills);
        System.out.print("Enter new skills (comma separated, or same to keep): ");
        List<String> newSkills = Arrays.asList(sc.nextLine().split(","));
        job.requiredSkills = Candidate.normalize(newSkills);

        saveJobs();
        System.out.println("Job updated successfully!");
    }

    static void deleteJob() {
        System.out.print("Enter Job ID to delete: ");
        int id = getIntInput();

        for (Application a : applications) {
            if (a.jobId == id) {
                System.out.println("Cannot delete! Applications exist for this job.");
                return;
            }
        }

        boolean removed = jobs.removeIf(j -> j.id == id);
        if (removed) {
            saveJobs();
            System.out.println("Job deleted successfully.");
        } else {
            System.out.println("Job ID not found!");
        }
    }

    // ===================== CANDIDATE FUNCTIONS =====================
    static void addCandidate() {
        String name = getNonEmptyString("Enter Your Name: ");
        System.out.print("Enter your skills (comma separated): ");
        List<String> skills = Arrays.asList(sc.nextLine().split(","));

        Candidate c = new Candidate(candidateId++, name, skills);
        candidates.add(c);
        saveCandidates();
        System.out.println("Registered successfully! Your Candidate ID is: " + c.id);
    }

    static void viewCandidateProfile() {
        System.out.print("Enter Candidate ID: ");
        int id = getIntInput();

        Candidate c = findCandidate(id);
        if (c == null) {
            System.out.println("Invalid Candidate ID!");
            return;
        }
        System.out.println("\n--- Profile ---");
        System.out.println("ID   : " + c.id);
        System.out.println("Name : " + c.name);
        System.out.println("Role : " + c.getRole());
        System.out.println("Skills: " + c.skills);
    }

    static void editCandidateSkills() {
        System.out.print("Enter Candidate ID: ");
        int id = getIntInput();

        Candidate c = findCandidate(id);
        if (c == null) {
            System.out.println("Invalid Candidate ID!");
            return;
        }

        System.out.println("Current Skills: " + c.skills);
        System.out.print("Enter new skills (comma separated): ");
        List<String> newSkills = Arrays.asList(sc.nextLine().split(","));
        c.skills = Candidate.normalize(newSkills);

        saveCandidates();
        System.out.println("Skills updated successfully!");
    }

    static void apply() {
        System.out.print("Enter Your Candidate ID: ");
        int cid = getIntInput();

        System.out.print("Enter Job ID to apply for: ");
        int jid = getIntInput();

        Candidate c = findCandidate(cid);
        Job j = findJob(jid);

        if (c == null || j == null) {
            System.out.println("Invalid Candidate ID or Job ID!");
            return;
        }

        for (Application a : applications) {
            if (a.candidateId == cid && a.jobId == jid) {
                System.out.println("You have already applied for this job!");
                return;
            }
        }

        double score = matcher.calculateScore(j.requiredSkills, c.skills);
        List<String> missing = matcher.missingSkills(j.requiredSkills, c.skills);

        applications.add(new Application(cid, jid, score, missing));
        saveApplications();

        System.out.println("\n=== APPLICATION RESULT ===");
        System.out.printf("Match Score  : %.1f%%%n", score);
        if (missing.isEmpty()) {
            System.out.println("Missing Skills: None — you have all required skills!");
        } else {
            System.out.println("Missing Skills: " + missing);
        }
    }

    static void viewSortedApplications() {
        System.out.print("Enter Job ID: ");
        int jid = getIntInput();

        Job job = findJob(jid);
        if (job == null) {
            System.out.println("Invalid Job ID!");
            return;
        }

        List<Application> list = new ArrayList<>();
        for (Application a : applications)
            if (a.jobId == jid) list.add(a);

        if (list.isEmpty()) {
            System.out.println("No applications found for this job.");
            return;
        }

        list.sort((a, b) -> Double.compare(b.matchScore, a.matchScore));

        System.out.println("\n--- Applications for: " + job.title + " ---");
        int rank = 1;
        for (Application a : list) {
            Candidate c = findCandidate(a.candidateId);
            String missingDisplay = a.missingSkills.isEmpty() ? "None" : a.missingSkills.toString();
            System.out.printf("#%d | %s | Score: %.1f%% | Missing: %s%n",
                    rank++, c.name, a.matchScore, missingDisplay);
        }
    }

    static void viewMyApplications() {
        System.out.print("Enter Candidate ID: ");
        int cid = getIntInput();

        Candidate c = findCandidate(cid);
        if (c == null) {
            System.out.println("Invalid Candidate ID!");
            return;
        }

        boolean found = false;
        System.out.println("\n--- Applications by " + c.name + " ---");
        for (Application a : applications) {
            if (a.candidateId == cid) {
                found = true;
                Job j = findJob(a.jobId);
                String missingDisplay = a.missingSkills.isEmpty() ? "None" : a.missingSkills.toString();
                System.out.printf("Job: %-20s | Score: %.1f%% | Missing: %s%n",
                        j.title, a.matchScore, missingDisplay);
            }
        }
        if (!found) {
            System.out.println("No applications found.");
        }
    }

    // ===================== HELPERS =====================
    static Candidate findCandidate(int id) {
        for (Candidate c : candidates)
            if (c.id == id) return c;
        return null;
    }

    static Job findJob(int id) {
        for (Job j : jobs)
            if (j.id == id) return j;
        return null;
    }

    // ===================== FILE HANDLING =====================
    static void saveCandidates() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("candidates.txt"))) {
            for (Candidate c : candidates)
                bw.write(c.id + "|" + c.name + "|" + String.join(",", c.skills) + "\n");
        } catch (IOException e) {
            System.out.println("Error saving candidates: " + e.getMessage());
        }
    }

    static void loadCandidates() {
        File file = new File("candidates.txt");
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length < 3) continue;
                candidates.add(new Candidate(Integer.parseInt(p[0]), p[1],
                        Arrays.asList(p[2].split(","))));
                candidateId = Math.max(candidateId, Integer.parseInt(p[0]) + 1);
            }
        } catch (IOException e) {
            System.out.println("Error loading candidates: " + e.getMessage());
        }
    }

    static void saveJobs() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("jobs.txt"))) {
            for (Job j : jobs)
                bw.write(j.id + "|" + j.title + "|" + String.join(",", j.requiredSkills) + "\n");
        } catch (IOException e) {
            System.out.println("Error saving jobs: " + e.getMessage());
        }
    }

    static void loadJobs() {
        File file = new File("jobs.txt");
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length < 3) continue;
                jobs.add(new Job(Integer.parseInt(p[0]), p[1],
                        Arrays.asList(p[2].split(","))));
                jobId = Math.max(jobId, Integer.parseInt(p[0]) + 1);
            }
        } catch (IOException e) {
            System.out.println("Error loading jobs: " + e.getMessage());
        }
    }

    static void saveApplications() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("applications.txt"))) {
            for (Application a : applications)
                bw.write(a.candidateId + "|" + a.jobId + "|" + a.matchScore + "|"
                        + String.join(",", a.missingSkills) + "\n");
        } catch (IOException e) {
            System.out.println("Error saving applications: " + e.getMessage());
        }
    }

    static void loadApplications() {
        File file = new File("applications.txt");
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length < 3) continue;
                List<String> missing = (p.length > 3 && !p[3].trim().isEmpty())
                        ? Arrays.asList(p[3].split(","))
                        : new ArrayList<>();
                applications.add(new Application(
                        Integer.parseInt(p[0]),
                        Integer.parseInt(p[1]),
                        Double.parseDouble(p[2]),
                        missing));
            }
        } catch (IOException e) {
            System.out.println("Error loading applications: " + e.getMessage());
        }
    }
}
