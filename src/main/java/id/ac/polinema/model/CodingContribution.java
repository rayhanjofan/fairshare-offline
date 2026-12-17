/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.polinema.model;

/**
 *
 * @author jopan
 */
public class CodingContribution extends ContributionItem{
    public CodingContribution(String memberName, String taskTitle, double hoursSpent, String reviewNote) {
        super(memberName, taskTitle, hoursSpent, reviewNote);
    }

    @Override
    public double calculatePoints() {
        return getHoursSpent() * 1.5;
    }
}
