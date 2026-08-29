import java.util.Scanner;

public class BankingLoanEligibilitySystem {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("==========================================");
        System.out.println("      BANKING & LOAN ELIGIBILITY SYSTEM");
        System.out.println("==========================================");

        System.out.print("Enter your name: ");
        String name = scanner.nextLine();

        System.out.print("Enter your age: ");
        int age = scanner.nextInt();

        System.out.print("Enter your monthly income: ");
        double income = scanner.nextDouble();

        System.out.print("Enter your monthly expenses: ");
        double expenses = scanner.nextDouble();

        System.out.print("Enter your credit score: ");
        int creditScore = scanner.nextInt();

        System.out.print("Enter requested loan amount: ");
        double loanAmount = scanner.nextDouble();

        System.out.print("Enter existing loan balance: ");
        double existingLoan = scanner.nextDouble();

        System.out.print("Enter years at current job: ");
        int employmentYears = scanner.nextInt();

        System.out.print("Are you a citizen? (true/false): ");
        boolean citizen = scanner.nextBoolean();

        System.out.print("Do you have a guarantor? (true/false): ");
        boolean guarantor = scanner.nextBoolean();

        // Calculate disposable income
        double disposableIncome = income - expenses;

        // Calculate debt-to-income ratio
        double debtToIncomeRatio;

        if (income > 0) {
            debtToIncomeRatio = (expenses / income) * 100;
        } else {
            debtToIncomeRatio = 100;
        }

        System.out.println("\n==========================================");
        System.out.println("              CUSTOMER PROFILE");
        System.out.println("==========================================");

        System.out.println("Name: " + name);
        System.out.println("Age: " + age);
        System.out.println("Monthly Income: " + income);
        System.out.println("Monthly Expenses: " + expenses);
        System.out.println("Disposable Income: " + disposableIncome);
        System.out.println("Credit Score: " + creditScore);
        System.out.println("Existing Loan: " + existingLoan);
        System.out.println("Employment: " + employmentYears + " years");

        /*
         * ==========================================
         * BASIC ELIGIBILITY
         * ==========================================
         */

        System.out.println("\n--- Basic Eligibility ---");

        if (age < 18) {

            System.out.println("Rejected: Applicant must be at least 18 years old.");

        } else if (!citizen) {

            System.out.println("Rejected: Applicant must be a citizen.");

        } else if (income <= 0) {

            System.out.println("Rejected: Income must be greater than zero.");

        } else {

            System.out.println("Basic requirements passed.");
        }

        /*
         * ==========================================
         * CREDIT SCORE ANALYSIS
         * ==========================================
         */

        System.out.println("\n--- Credit Score Analysis ---");

        if (creditScore >= 750) {

            System.out.println("Credit Rating: Excellent");

        } else if (creditScore >= 700) {

            System.out.println("Credit Rating: Very Good");

        } else if (creditScore >= 650) {

            System.out.println("Credit Rating: Good");

        } else if (creditScore >= 600) {

            System.out.println("Credit Rating: Fair");

        } else {

            System.out.println("Credit Rating: Poor");
        }

        /*
         * ==========================================
         * DEBT-TO-INCOME ANALYSIS
         * ==========================================
         */

        System.out.println("\n--- Financial Health ---");

        System.out.printf("Debt-to-Income Ratio: %.2f%%%n",
                debtToIncomeRatio);

        if (debtToIncomeRatio <= 30) {

            System.out.println("Financial Health: Excellent");

        } else if (debtToIncomeRatio <= 40) {

            System.out.println("Financial Health: Good");

        } else if (debtToIncomeRatio <= 50) {

            System.out.println("Financial Health: Risky");

        } else {

            System.out.println("Financial Health: Critical");
        }

        /*
         * ==========================================
         * LOAN LIMIT
         * ==========================================
         */

        double maximumLoan;

        if (income >= 200000 && creditScore >= 750) {

            maximumLoan = income * 12;

        } else if (income >= 100000 && creditScore >= 700) {

            maximumLoan = income * 8;

        } else if (income >= 50000 && creditScore >= 650) {

            maximumLoan = income * 5;

        } else if (income >= 30000 && creditScore >= 600) {

            maximumLoan = income * 3;

        } else {

            maximumLoan = 0;
        }

        System.out.println("\n--- Loan Limit ---");
        System.out.println("Maximum Eligible Loan: " + maximumLoan);

        /*
         * ==========================================
         * LOAN ELIGIBILITY
         * ==========================================
         */

        boolean eligible = true;

        if (age < 18) {
            eligible = false;
        }

        if (!citizen) {
            eligible = false;
        }

        if (income <= 0) {
            eligible = false;
        }

        if (creditScore < 600) {
            eligible = false;
        }

        if (loanAmount > maximumLoan) {
            eligible = false;
        }

        if (debtToIncomeRatio > 50) {
            eligible = false;
        }

        /*
         * ==========================================
         * GUARANTOR REQUIREMENT
         * ==========================================
         */

        boolean guarantorRequired = false;

        if (creditScore < 650) {

            guarantorRequired = true;

        } else if (debtToIncomeRatio > 40) {

            guarantorRequired = true;

        } else if (loanAmount > income * 4) {

            guarantorRequired = true;
        }

        System.out.println("\n--- Guarantor Assessment ---");

        if (guarantorRequired) {

            System.out.println("A guarantor is required.");

            if (guarantor) {

                System.out.println("Guarantor provided: Approved.");

            } else {

                System.out.println("Guarantor provided: No.");
                eligible = false;
            }

        } else {

            System.out.println("No guarantor is required.");
        }

        /*
         * ==========================================
         * EMPLOYMENT STABILITY
         * ==========================================
         */

        System.out.println("\n--- Employment Assessment ---");

        if (employmentYears >= 5) {

            System.out.println("Employment Stability: Excellent");

        } else if (employmentYears >= 3) {

            System.out.println("Employment Stability: Good");

        } else if (employmentYears >= 1) {

            System.out.println("Employment Stability: Fair");

        } else {

            System.out.println("Employment Stability: Poor");

            if (loanAmount > income * 2) {

                eligible = false;
                System.out.println("Loan amount too high for employment history.");
            }
        }

        /*
         * ==========================================
         * LOAN RISK LEVEL
         * ==========================================
         */

        System.out.println("\n--- Loan Risk Assessment ---");

        int riskScore = 0;

        if (creditScore < 650) {
            riskScore += 30;
        } else if (creditScore < 700) {
            riskScore += 15;
        }

        if (debtToIncomeRatio > 50) {
            riskScore += 30;
        } else if (debtToIncomeRatio > 40) {
            riskScore += 15;
        }

        if (employmentYears < 1) {
            riskScore += 20;
        } else if (employmentYears < 3) {
            riskScore += 10;
        }

        if (existingLoan > income * 6) {
            riskScore += 20;
        }

        if (loanAmount > income * 5) {
            riskScore += 20;
        }

        if (riskScore <= 20) {

            System.out.println("Risk Level: LOW");

        } else if (riskScore <= 50) {

            System.out.println("Risk Level: MEDIUM");

        } else {

            System.out.println("Risk Level: HIGH");
        }

        /*
         * ==========================================
         * FINAL DECISION
         * ==========================================
         */

        System.out.println("\n==========================================");
        System.out.println("             FINAL LOAN DECISION");
        System.out.println("==========================================");

        if (eligible) {

            if (riskScore <= 20) {

                System.out.println("Decision: LOAN APPROVED");
                System.out.println("Interest Rate: 8%");

            } else if (riskScore <= 50) {

                System.out.println("Decision: LOAN APPROVED WITH CONDITIONS");
                System.out.println("Interest Rate: 11%");

            } else {

                System.out.println("Decision: LOAN APPROVED WITH HIGH RISK");
                System.out.println("Interest Rate: 15%");
            }

        } else {

            System.out.println("Decision: LOAN REJECTED");

            /*
             * Nested rejection reasons
             */

            if (age < 18) {
                System.out.println("Reason: Applicant is underage.");
            }

            if (!citizen) {
                System.out.println("Reason: Applicant is not a citizen.");
            }

            if (creditScore < 600) {
                System.out.println("Reason: Credit score is too low.");
            }

            if (loanAmount > maximumLoan) {
                System.out.println("Reason: Requested amount exceeds loan limit.");
            }

            if (debtToIncomeRatio > 50) {
                System.out.println("Reason: Debt-to-income ratio is too high.");
            }

            if (guarantorRequired && !guarantor) {
                System.out.println("Reason: Required guarantor was not provided.");
            }
        }

        /*
         * ==========================================
         * SPECIAL CUSTOMER CATEGORY
         * ==========================================
         */

        System.out.println("\n--- Customer Category ---");

        if (creditScore >= 750 && income >= 200000) {

            System.out.println("Category: PREMIUM CUSTOMER");

        } else if (creditScore >= 700 && income >= 100000) {

            System.out.println("Category: GOLD CUSTOMER");

        } else if (creditScore >= 650 && income >= 50000) {

            System.out.println("Category: SILVER CUSTOMER");

        } else {

            System.out.println("Category: STANDARD CUSTOMER");
        }

        System.out.println("\n==========================================");
        System.out.println("        END OF BANKING SYSTEM");
        System.out.println("==========================================");

        scanner.close();
    }
}

