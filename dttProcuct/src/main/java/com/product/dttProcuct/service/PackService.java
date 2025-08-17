package com.product.dttProcuct.service;

import com.product.dttProcuct.dto.PackDto;
import com.product.dttProcuct.dto.ResponseDto;
import com.product.dttProcuct.exception.PackNotFoundException;
import com.product.dttProcuct.mapper.PackMapper;
import com.product.dttProcuct.model.Pack;
import com.product.dttProcuct.model.Product;
import com.product.dttProcuct.repository.PackRepository;
import com.product.dttProcuct.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PackService {

    private final PackRepository packRepository;
    private final ProductRepository productRepository;
    private final PackMapper packMapper;

    public Optional<ResponseDto> createPack(PackDto packDto) {
        try {
            Pack pack = packMapper.toEntity(packDto);

            // Récupérer les produits associés
            List<Product> products = productRepository.findAllById(packDto.getProductIds());
            if (products.isEmpty()) {
                log.warn("Aucun produit trouvé pour les IDs : {}", packDto.getProductIds());
                return Optional.empty();
            }
            pack.setProducts(products);
            pack.setCreatedDate(LocalDateTime.now());
            pack.setActive(true);

            Pack savedPack = packRepository.save(pack);
            log.info("Pack créé avec succès : id={}", savedPack.getId());

            PackDto savedPackDto = packMapper.toDto(savedPack);
            return Optional.of(new ResponseDto(savedPackDto));
        } catch (Exception e) {
            log.error("Erreur lors de la création du pack", e);
            return Optional.empty();
        }
    }

    public Optional<PackDto> getPackById(Long id) {
        return packRepository.findById(id)
                .map(packMapper::toDto)
                .or(() -> {
                    log.warn("Pack non trouvé avec id {}", id);
                    return Optional.empty();
                });
    }

    public List<PackDto> getAllPacks() {
        return packRepository.findAll().stream()
                .map(packMapper::toDto)
                .collect(Collectors.toList());
    }

    public Optional<ResponseDto> updatePack(Long id, PackDto packDto) {
        return packRepository.findById(id).map(existingPack -> {
            existingPack.setName(packDto.getName());
            existingPack.setDescription(packDto.getDescription());
            existingPack.setPrice(packDto.getPrice());
            existingPack.setStockQuantity(packDto.getStockQuantity());
            existingPack.setImageUrl(packDto.getImageUrl());
            existingPack.setActive(packDto.isActive());
            existingPack.setCreatedDate(packDto.getCreatedDate());

            List<Product> products = productRepository.findAllById(packDto.getProductIds());
            if (products.isEmpty()) {
                log.warn("Aucun produit trouvé pour les IDs : {}", packDto.getProductIds());
                throw new IllegalArgumentException("Aucun produit trouvé pour les IDs fournis");
            }
            existingPack.setProducts(products);

            Pack updatedPack = packRepository.save(existingPack);
            log.info("Pack mis à jour avec succès : id={}", id);

            return new ResponseDto(packMapper.toDto(updatedPack));
        });
    }

    public void deletePack(Long id) {
        Pack pack = packRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Pack non trouvé pour suppression, id={}", id);
                    return new PackNotFoundException("Pack non trouvé avec id: " + id);
                });

        packRepository.delete(pack);
        log.info("Pack supprimé avec succès, id={}", id);
    }

    public ResponseDto disablePack(Long id) {
        Pack pack = packRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Pack non trouvé pour désactivation, id={}", id);
                    return new PackNotFoundException("Pack non trouvé avec id: " + id);
                });

        pack.setActive(false);
        packRepository.save(pack);
        log.info("Pack désactivé avec succès, id={}", id);

        return new ResponseDto("Pack désactivé avec succès");
    }
}
