package com.softtek.inventory.service;

import com.softtek.inventory.domain.Asset;
import com.softtek.inventory.domain.AssetStatus;
import com.softtek.inventory.domain.Category;
import com.softtek.inventory.dto.request.AssetCreateRequest;
import com.softtek.inventory.dto.request.AssetFilter;
import com.softtek.inventory.dto.request.AssetUpdateRequest;
import com.softtek.inventory.dto.response.AssetResponse;
import com.softtek.inventory.dto.response.PageResponse;
import com.softtek.inventory.exception.BusinessException;
import com.softtek.inventory.exception.ResourceNotFoundException;
import com.softtek.inventory.mapper.AssetMapper;
import com.softtek.inventory.repository.AssetRepository;
import com.softtek.inventory.spec.AssetSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de negocio para administrar activos.
 */
@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetRepository assetRepository;
    private final CategoryService categoryService;
    private final FolioService folioService;
    private final AssetStateTransitionValidator transitionValidator;
    private final AssetMapper assetMapper;

    /**
     * Busca activos según filtros y pagina los resultados.
     *
     * @param filter los criterios de búsqueda
     * @param pageable la configuración de paginación
     * @return página de activos en formato DTO
     */
    @Transactional(readOnly = true)
    public PageResponse<AssetResponse> search(AssetFilter filter, Pageable pageable) {
        Page<AssetResponse> page = assetRepository
                .findAll(AssetSpecifications.withFilter(filter), pageable)
                .map(assetMapper::toResponse);
        return PageResponse.from(page);
    }

    /**
     * Obtiene la lista completa de entidades de activo que coinciden con el filtro.
     *
     * @param filter los criterios de búsqueda
     * @return lista de activos
     */
    @Transactional(readOnly = true)
    public List<Asset> searchEntities(AssetFilter filter) {
        return assetRepository.findAll(AssetSpecifications.withFilter(filter));
    }

    /**
     * Devuelve los detalles de un activo por su identificador.
     *
     * @param id el identificador del activo
     * @return datos del activo
     */
    @Transactional(readOnly = true)
    public AssetResponse findById(String id) {
        return assetMapper.toResponse(getEntity(id));
    }

    /**
     * Crea un nuevo activo con el folio generado y categoría asociada.
     */
    @Transactional
    public AssetResponse create(AssetCreateRequest request) {
        if (assetRepository.existsBySerialNumberIgnoreCase(request.serialNumber())) {
            throw new BusinessException("Ya existe un activo con el numero de serie " + request.serialNumber());
        }

        Category category = categoryService.getEntity(request.categoryId());

        Asset asset = Asset.builder()
                .serialNumber(request.serialNumber())
                .brandModel(request.brandModel())
                .acquisitionCost(request.acquisitionCost())
                .category(category)
                .status(AssetStatus.DISPONIBLE)
                .inventoryFolio(folioService.generateFolio(category))
                .build();

        return assetMapper.toResponse(assetRepository.save(asset));
    }

    /**
     * Actualiza los datos de un activo existente.
     *
     * @param id el identificador del activo
     * @param request los nuevos datos del activo
     * @return el activo actualizado
     */
    @Transactional
    public AssetResponse update(String id, AssetUpdateRequest request) {
        Asset asset = getEntity(id);

        if (asset.getStatus() == AssetStatus.BAJA) {
            throw new BusinessException("No se puede modificar un activo dado de baja");
        }

        if (assetRepository.existsBySerialNumberIgnoreCaseAndIdNot(request.serialNumber(), id)) {
            throw new BusinessException("Ya existe otro activo con el numero de serie " + request.serialNumber());
        }

        Category category = categoryService.getEntity(request.categoryId());

        asset.setSerialNumber(request.serialNumber());
        asset.setBrandModel(request.brandModel());
        asset.setAcquisitionCost(request.acquisitionCost());
        asset.setCategory(category);

        return assetMapper.toResponse(assetRepository.save(asset));
    }

    /**
     * Cambia el estado de un activo validando la transición.
     *
     * @param id el identificador del activo
     * @param newStatus el nuevo estado a aplicar
     * @return el activo con el estado actualizado
     */
    @Transactional
    public AssetResponse changeStatus(String id, AssetStatus newStatus) {
        Asset asset = getEntity(id);
        transitionValidator.validate(asset.getStatus(), newStatus);
        asset.setStatus(newStatus);
        return assetMapper.toResponse(assetRepository.save(asset));
    }

    /**
     * Obtiene una entidad de activo o lanza excepción si no existe.
     */
    private Asset getEntity(String id) {
        return assetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el activo con id " + id));
    }
}
