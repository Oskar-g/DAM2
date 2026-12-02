-- Función almacenada de la opción 6 (copiada del enunciado de la tarea UT2)
CREATE OR REPLACE FUNCTION veroficina (
    p_codofi     IN  Oficinas.CodigoOficina%TYPE,
    p_ciudad     OUT Oficinas.Ciudad%TYPE,
    p_pais       OUT Oficinas.Pais%TYPE,
    p_region     OUT Oficinas.Region%TYPE,
    p_direccion1 OUT Oficinas.LineaDireccion1%TYPE
) RETURN NUMBER IS
    v_num_empleados NUMBER := 0;
BEGIN
    -- Consultar los datos directamente en la tabla Oficinas
    SELECT Ciudad, Pais, Region, LineaDireccion1
    INTO p_ciudad, p_pais, p_region, p_direccion1
    FROM Oficinas
    WHERE CodigoOficina = p_codofi;

    -- Contar los empleados
    SELECT COUNT(*)
    INTO v_num_empleados
    FROM Empleados
    WHERE CodigoOficina = p_codofi;

    -- Devolver la cantidad de empleados en el RETURN
    RETURN v_num_empleados;

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        -- Solo se ejecuta si el código de oficina no está en la tabla Oficinas
        p_ciudad     := 'NO EXISTE OFICINA';
        p_pais       := 'NO EXISTE OFICINA';
        p_region     := NULL;
        p_direccion1 := NULL;
        RETURN 0;
END veroficina;
/
