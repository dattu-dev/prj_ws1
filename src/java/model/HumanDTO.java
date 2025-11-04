/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.util.Date;

/**
 *
 * @author uydat
 */
public class HumanDTO {

    private int humanId;
    private String humanName;
    private Date dob;
    private boolean gender;
    private int typeId;
    private String userHuman;
    private String passHuman;
    private String role;
    private boolean isActive;

    public HumanDTO() {
    }

    public HumanDTO(int humanId, String humanName, Date dob, boolean gender, int typeId,
            String userHuman, String passHuman, String role, boolean isActive) {
        this.humanId = humanId;
        this.humanName = humanName;
        this.dob = dob;
        this.gender = gender;
        this.typeId = typeId;
        this.userHuman = userHuman;
        this.passHuman = passHuman;
        this.role = role;
        this.isActive = isActive;
    }

    public int getHumanId() {
        return humanId;
    }

    public void setHumanId(int humanId) {
        this.humanId = humanId;
    }

    public String getHumanName() {
        return humanName;
    }

    public void setHumanName(String humanName) {
        this.humanName = humanName;
    }

    public Date getDob() {
        return dob;
    }

    public void setDob(Date dob) {
        this.dob = dob;
    }

    public boolean isGender() {
        return gender;
    }

    public void setGender(boolean gender) {
        this.gender = gender;
    }

    public int getTypeId() {
        return typeId;
    }

    public void setTypeId(int typeId) {
        this.typeId = typeId;
    }

    public String getUserHuman() {
        return userHuman;
    }

    public void setUserHuman(String userHuman) {
        this.userHuman = userHuman;
    }

    public String getPassHuman() {
        return passHuman;
    }

    public void setPassHuman(String passHuman) {
        this.passHuman = passHuman;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    @Override
    public String toString() {
        return "Human{" + "humanId=" + humanId + ", humanName=" + humanName
                + ", dob=" + dob + ", gender=" + gender + ", typeId=" + typeId
                + ", userHuman=" + userHuman + ", role=" + role + ", isActive=" + isActive + '}';
    }
}
