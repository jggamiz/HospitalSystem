# make run DB_USER=otro_user DB_PASS=otra_pass
DB_USER ?= x
DB_PASS ?= x

MVN = mvn

.PHONY: all compile run clean

all: compile

compile:
	@echo "--- Compilando el proyecto... ---"
	$(MVN) compile

run: compile
	@if test $(DB_USER) = "x"; then echo "Debe proporcionar sus credenciales para la base de datos" && exit 1; fi
	@echo "--- Ejecutando aplicación como usuario: [$(DB_USER)] ---"
	@echo "Asegúrate de estar en la VPN de la UGR o Eduroam."
	$(MVN) exec:java -Dexec.args="$(DB_USER) $(DB_PASS)"

clean:
	@echo "--- Limpiando el proyecto... ---"
	$(MVN) clean
