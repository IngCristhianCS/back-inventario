package com.softtek.inventory.service;

import com.softtek.inventory.domain.Category;
import com.softtek.inventory.repository.AssetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Year;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FolioServiceTest {

    @Mock
    private AssetRepository assetRepository;

    @InjectMocks
    private FolioService folioService;

    @Test
    void generaFolioConFormatoEsperado() {
        String year = String.valueOf(Year.now().getValue());
        when(assetRepository.findMaxSequence(anyString(), anyString())).thenReturn(0);

        Category category = Category.builder().name("Laptop").prefixCode("LAP").build();

        String folio = folioService.generateFolio(category);

        assertThat(folio).isEqualTo("LAP-" + year + "-001");
    }

    @Test
    void incrementaConsecutivo() {
        String year = String.valueOf(Year.now().getValue());
        when(assetRepository.findMaxSequence(anyString(), anyString())).thenReturn(14);

        Category category = Category.builder().name("Monitor").prefixCode("MON").build();

        String folio = folioService.generateFolio(category);

        assertThat(folio).isEqualTo("MON-" + year + "-015");
    }
}
