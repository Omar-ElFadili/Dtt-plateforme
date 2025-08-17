package com.product.dttProcuct.controller;

import com.product.dttProcuct.dto.PackDto;
import com.product.dttProcuct.dto.ResponseDto;
import com.product.dttProcuct.exception.PackNotFoundException;
import com.product.dttProcuct.service.PackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.method.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/pack")
@RequiredArgsConstructor
public class PackController {

    private final PackService packService;

    @PostMapping
    public ResponseEntity<PackDto> addPack(@RequestBody @Valid PackDto packDto){
        Optional<ResponseDto> createdPack = packService.createPack(packDto);
        PackDto createdPackDto = (PackDto) createdPack.map(ResponseDto::getData).orElse(null);
        return new ResponseEntity<>(createdPackDto, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PackDto> getPackById(@PathVariable Long id) throws PackNotFoundException {
        Optional<PackDto> packDto = packService.getPackById(id);
        return packDto.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseDto> updatePack(@PathVariable Long id,
                                                  @RequestBody @Valid PackDto packDto) throws PackNotFoundException {
        Optional<ResponseDto> updatedPack = packService.updatePack(id, packDto);
        return updatedPack.map(ResponseEntity::ok)
                .orElseThrow(() -> new PackNotFoundException("Pack not found with id: " + id));
    }

    @GetMapping
    private ResponseEntity<List<PackDto>> getAllPacks() {
        return new ResponseEntity<>(packService.getAllPacks(), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseDto> deletePack(@PathVariable Long id) throws PackNotFoundException {
        packService.deletePack(id);
        return new ResponseEntity<>(new ResponseDto("Pack deleted successfully"), HttpStatus.OK);
    }

    @PutMapping("/disable/{id}")
    public ResponseEntity<ResponseDto> disablePack(@PathVariable Long id) throws PackNotFoundException {
        ResponseDto disabledPack = packService.disablePack(id);
        return new ResponseEntity<>(disabledPack, HttpStatus.OK);
    }
}