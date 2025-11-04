/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package model;

import java.util.List;

/**
 *
 * @author uydat
 */
public interface IHumanDAO {

    List<HumanDTO> getAllHumans();

    HumanDTO getHumanById(int humanId);

    HumanDTO getHumanByUsername(String username);

    boolean createHuman(HumanDTO human);

    boolean updateHuman(HumanDTO human);

    boolean deleteHuman(int humanId);

    boolean updateStatus(int humanId, boolean isActive);

    boolean validateLogin(String username, String password);

    boolean checkUsername(String username);

    int getFailedLoginAttempts(String username);

    void updateFailedLoginAttempts(String username, int attempts);

    void resetFailedLoginAttempts(String username);
    
    int getNextHumanId();
}
