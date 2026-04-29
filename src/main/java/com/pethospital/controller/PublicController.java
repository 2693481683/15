package com.pethospital.controller;

import com.pethospital.common.Result;
import com.pethospital.entity.Pet;
import com.pethospital.entity.PetOwner;
import com.pethospital.repository.PetOwnerRepository;
import com.pethospital.repository.PetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    @Autowired
    private PetOwnerRepository petOwnerRepository;
    
    @Autowired
    private PetRepository petRepository;

    @GetMapping("/pet-owners")
    public Result<List<PetOwner>> getAllPetOwners() {
        return Result.success(petOwnerRepository.findAll());
    }

    @GetMapping("/pet-owners/{id}")
    public Result<PetOwner> getPetOwnerById(@PathVariable Long id) {
        Optional<PetOwner> owner = petOwnerRepository.findById(id);
        return owner.map(Result::success)
            .orElse(Result.error("宠物主人不存在"));
    }

    @GetMapping("/pets")
    public Result<List<Pet>> getAllPets() {
        return Result.success(petRepository.findAll());
    }

    @GetMapping("/pets/{id}")
    public Result<Pet> getPetById(@PathVariable Long id) {
        Optional<Pet> pet = petRepository.findById(id);
        return pet.map(Result::success)
            .orElse(Result.error("宠物不存在"));
    }

    @GetMapping("/pets/owner/{ownerId}")
    public Result<List<Pet>> getPetsByOwnerId(@PathVariable Long ownerId) {
        List<Pet> pets = petRepository.findByOwnerId(ownerId);
        return Result.success(pets);
    }
}
