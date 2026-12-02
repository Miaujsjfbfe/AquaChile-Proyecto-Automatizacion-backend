package com.aquachile.psicolaboralApi.CV;

import com.aquachile.psicolaboralApi.Dto.CvGuardado;
import org.springframework.web.multipart.MultipartFile;

public interface CvStorageService {
    CvGuardado guardar(MultipartFile cv, String nombrePostulante);
    byte[] leer(String archivoId);
}