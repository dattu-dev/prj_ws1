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
public interface IHumanTypeDAO {

    List<HumanTypeDTO> getAllTypes();

    HumanTypeDTO getTypeById(int typeId);

    boolean createType(HumanTypeDTO type);

    boolean updateType(HumanTypeDTO type);

    boolean deleteType(int typeId);
}
