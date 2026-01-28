DROP TABLE Facturas CASCADE CONSTRAINTS;

CREATE TABLE Facturas (
    ID_Factura NUMBER(10) PRIMARY KEY,
    Fecha_emision DATE NOT NULL,
    Importe_total NUMBER(12,2) NOT NULL,
    Estado_pago NUMBER(1),
    Detalles VARCHAR2(200),
    DNI_Paciente VARCHAR2(16),
    CONSTRAINT chk_estado_pago CHECK (Estado_pago IN (0,1))
);


-- Trigger para RSS.2: El importe de la factura no puede ser negativo
CREATE OR REPLACE TRIGGER importe_no_negativo
	BEFORE 
	INSERT OR UPDATE OF Importe_total ON Facturas
	FOR EACH ROW
BEGIN
	IF :NEW.Importe_total < 0 THEN 
		raise_application_error(-20001, 'RSS.2: El importe de la factura no puede ser negativo');
	END IF;
END;
/

-- Trigger para RSS.2: Validar que importe no sea cero cuando se marca como pagada
CREATE OR REPLACE TRIGGER importe_valido_pagado
	BEFORE 
	UPDATE OF Estado_pago ON Facturas
	FOR EACH ROW
BEGIN
	-- Si se marca como pagada, el importe debe ser mayor que cero
	IF :NEW.Estado_pago = 1 AND :NEW.Importe_total <= 0 THEN
		raise_application_error(-20003, 'RSS.2: No se puede pagar una factura con importe cero o negativo');
	END IF;
END;
/


INSERT INTO Facturas VALUES (1, SYSDATE - 30, 1500.75, 1, 'Consulta general', '12345678Z');
INSERT INTO Facturas VALUES (2, SYSDATE - 15, 2300.50, 1, 'Cirugía menor', '87654321X');
INSERT INTO Facturas VALUES (3, SYSDATE - 5, 850.00, 0, 'Radiografía', '11111111H');
INSERT INTO Facturas VALUES (4, TO_DATE('2024-01-15', 'YYYY-MM-DD'), 3200.00, 1, 'Hospitalización - Neumología', '22222222J');
INSERT INTO Facturas VALUES (5, TO_DATE('2024-01-22', 'YYYY-MM-DD'), 1850.50, 1, 'Laboratorio - Análisis clínicos', '33333333P');
INSERT INTO Facturas VALUES (6, TO_DATE('2024-02-10', 'YYYY-MM-DD'), 4200.75, 0, 'Cirugía mayor - Ortopedia', '44444444A');
INSERT INTO Facturas VALUES (7, TO_DATE('2024-02-28', 'YYYY-MM-DD'), 950.25, 1, 'Consulta especializada - Cardiología', '55555555K');
INSERT INTO Facturas VALUES (8, TO_DATE('2024-03-05', 'YYYY-MM-DD'), 3100.00, 1, 'Tomografía axial computarizada', '66666666Q');
INSERT INTO Facturas VALUES (9, TO_DATE('2024-03-18', 'YYYY-MM-DD'), 1250.80, 0, 'Fisioterapia - 10 sesiones', '77777777B');
INSERT INTO Facturas VALUES (10, TO_DATE('2024-04-02', 'YYYY-MM-DD'), 2750.40, 1, 'Maternidad - Parto natural', '88888888Y');
INSERT INTO Facturas VALUES (11, TO_DATE('2024-05-20', 'YYYY-MM-DD'), 5200.00, 0, 'Intervención - Neurocirugía', '99999999R');
INSERT INTO Facturas VALUES (12, TO_DATE('2024-06-05', 'YYYY-MM-DD'), 890.30, 1, 'Urgencias - Atención primaria', '50607080L');

COMMIT


select * from Facturas



DROP TABLE MEDICAMENTO CASCADE CONSTRAINTS;

CREATE TABLE MEDICAMENTO (
    CODIGO_NACIONAL VARCHAR2(8) PRIMARY KEY,
    NOMBRE_COMERCIAL VARCHAR2(50),
    PRINCIPIO_ACTIVO VARCHAR2(50),
    FORMA_FARMACEUTICA VARCHAR2(30),
    DOSIS VARCHAR2(20),
    UNIDADES_DISPONIBLES NUMBER CONSTRAINT unidades_disponibles_no_negativo CHECK (UNIDADES_DISPONIBLES >= 0),
    PRECIO_DOSIS NUMBER(6,2) CONSTRAINT precio_dosis_no_negativo CHECK (PRECIO_DOSIS >= 0)
);


CREATE OR REPLACE TRIGGER no_stock_negativo
BEFORE UPDATE OF unidades_disponibles ON MEDICAMENTO
FOR EACH ROW
BEGIN
    IF :NEW.unidades_disponibles < 0 THEN
        RAISE_APPLICATION_ERROR(-20002, 'Error: No hay suficientes unidades disponibles');
    END IF;
END;

INSERT INTO MEDICAMENTO VALUES('00012345', 'Ibuprofeno Normon 600 mg', 'Ibuprofeno', 'Comprimido', '600 mg', 120, 0.35);
INSERT INTO MEDICAMENTO VALUES('00023456', 'Paracetamol Cinfa 1 g', 'Paracetamol', 'Comprimido', '1 g', 200, 0.25);
INSERT INTO MEDICAMENTO VALUES('00034567', 'Omeprazol Sandoz 20 mg', 'Omeprazol', 'Capsula', '20 mg', 150, 0.42);
INSERT INTO MEDICAMENTO VALUES('00045678', 'Amoxicilina Normon 500 mg', 'Amoxicilina', 'Capsula', '500 mg', 80, 0.60);
INSERT INTO MEDICAMENTO VALUES('00056789', 'Enantyum 25 mg', 'Dexketoprofeno', 'Comprimido', '25 mg', 95, 0.50);
INSERT INTO MEDICAMENTO VALUES('00067890', 'Aspirina Bayer 500 mg', 'Ácido Acetilsalicílico', 'Comprimido', '500 mg', 300, 0.20);
INSERT INTO MEDICAMENTO VALUES('00078901', 'Ventolin Inhalador', 'Salbutamol', 'Inhalador', '100 mcg', 40, 3.50);
INSERT INTO MEDICAMENTO VALUES('00089012', 'Lexatin 1.5 mg', 'Bromazepam', 'Comprimido', '1.5 mg', 60, 0.80);
INSERT INTO MEDICAMENTO VALUES('00101234', 'Aerius 5 mg', 'Desloratadina', 'Comprimido', '5 mg', 110, 0.45);
COMMIT;


select * from MEDICAMENTO;
