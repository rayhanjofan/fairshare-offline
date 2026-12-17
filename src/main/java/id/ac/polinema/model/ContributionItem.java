/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.polinema.model;

/**
 *
 * @author jopan
 */
public abstract class ContributionItem implements Reviewable{
    private final String memberName;
    private final String taskTitle;
    private final double hoursSpent;
    private final String reviewNote;
    public ContributionItem(String memberName, String taskTitle, double hoursSpent, String reviewNote) {
        this.memberName = memberName;
        this.taskTitle = taskTitle;
        this.hoursSpent = hoursSpent;
        this.reviewNote = reviewNote;
    }

    public abstract double calculatePoints();

    public String getMemberName() { return memberName; }
    public String getTaskTitle() { return taskTitle; }
    public double getHoursSpent() { return hoursSpent; }

    @Override
    public String getReviewNote() { return reviewNote; }

    @Override
    public boolean isVerified() { return reviewNote != null && !reviewNote.isBlank(); }
}
