#!/bin/bash

# =============================================
# SCRIPT DE INSTALAÇÃO - AMBIENTE DEV UBUNTU
# Sistema de Benefícios (Spring Boot + Angular)
# =============================================

set -e  # Para o script em caso de erro

# Cores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Funções de log
log_info()    { echo -e "${BLUE}[INFO]${NC} $1"; }
log_success() { echo -e "${GREEN}[SUCCESS]${NC} $1"; }
log_warning() { echo -e "${YELLOW}[WARNING]${NC} $1"; }
log_error()   { echo -e "${RED}[ERROR]${NC} $1"; }

# Função para verificar se comando existe
command_exists() { command -v "$1" >/dev/null 2>&1; }

# Cabeçalho
echo "============================================="
echo "  INSTALAÇÃO AMBIENTE DESENVOLVIMENTO"
echo "  Sistema de Benefícios - Full Stack"
echo "============================================="
echo

# Verificar se é Ubuntu
if [ -f /etc/os-release ]; then
    . /etc/os-release
    if [ "$ID" != "ubuntu" ]; then
        log_error "Este script é específico para Ubuntu."
        exit 1
    fi
else
    log_error "Não foi possível identificar a distribuição."
    exit 1
fi

# Verificar se é sudo
if [ "$EUID" -ne 0 ]; then
    log_error "Por favor, execute com sudo:"
    echo "sudo ./install-dev-environment.sh"
    exit 1
fi

USERNAME=${SUDO_USER:-$USER}

log_info "Iniciando instalação do ambiente de desenvolvimento..."

# =============================================
# 1. ATUALIZAR SISTEMA
# =============================================
log_info "1. Atualizando sistema..."
apt update && apt upgrade -y
apt install -y curl wget git unzip software-properties-common apt-transport-https ca-certificates gnupg lsb-release

# =============================================
# 2. REMOVER VERSÕES ANTIGAS
# =============================================
log_info "2. Removendo versões antigas..."
apt remove --purge -y openjdk-11-* openjdk-8-* nodejs npm maven docker docker-engine docker.io containerd runc 2>/dev/null || true
rm -rf /usr/local/bin/npm /usr/local/share/man/man1/node* /usr/local/lib/node_modules ~/.npm ~/.node-gyp ~/.nvm /usr/share/maven* /etc/maven ~/.m2 /var/lib/docker /var/lib/containerd 2>/dev/null || true
apt autoremove -y
apt autoclean -y

# =============================================
# 3. INSTALAR JAVA 17
# =============================================
log_info "3. Instalando Java 17..."
apt install -y openjdk-17-jdk openjdk-17-jre
JAVA_HOME_PATH=$(dirname $(dirname $(readlink -f $(which javac))))
echo "export JAVA_HOME=$JAVA_HOME_PATH" > /etc/profile.d/java.sh
echo "export PATH=\$JAVA_HOME/bin:\$PATH" >> /etc/profile.d/java.sh
chmod +x /etc/profile.d/java.sh
log_success "Java instalado:"
java -version
javac -version

# =============================================
# 4. INSTALAR MAVEN
# =============================================
log_info "4. Instalando Maven..."
apt install -y maven
log_success "Maven instalado:"
mvn -version

# =============================================
# 5. INSTALAR NODE.js 18
# =============================================
log_info "5. Instalando Node.js 18..."
curl -fsSL https://deb.nodesource.com/setup_18.x | bash -
apt install -y nodejs
log_success "Node.js instalado:"
node --version
npm --version

# =============================================
# 6. INSTALAR ANGULAR CLI
# =============================================
log_info "6. Instalando Angular CLI..."
npm install -g @angular/cli@17

# Garantir que o PATH do npm global esteja acessível
NPM_PREFIX=$(npm config get prefix)
if [[ ":$PATH:" != *":$NPM_PREFIX/bin:"* ]]; then
    echo "export PATH=\$PATH:$NPM_PREFIX/bin" >> /etc/profile.d/npm.sh
    chmod +x /etc/profile.d/npm.sh
fi

# =============================================
# 7. INSTALAR DOCKER + DOCKER COMPOSE (plugin V2)
# =============================================
log_info "7. Instalando Docker e Docker Compose..."

install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | gpg --dearmor -o /etc/apt/keyrings/docker.gpg
chmod a+r /etc/apt/keyrings/docker.gpg
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo "$VERSION_CODENAME") stable" | tee /etc/apt/sources.list.d/docker.list > /dev/null

apt update
apt install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

usermod -aG docker $USERNAME
systemctl enable docker
systemctl start docker

log_success "Docker instalado:"
docker --version
docker compose version

# =============================================
# 8. CONFIGURAÇÕES FINAIS
# =============================================
log_info "8. Aplicando configurações finais..."
mkdir -p /home/$USERNAME/projects
chown $USERNAME:$USERNAME /home/$USERNAME/projects

# =============================================
# 9. VERIFICAÇÃO FINAL
# =============================================
log_info "9. Verificando instalações..."
echo
echo "============================================="
echo "          VERIFICAÇÃO FINAL"
echo "============================================="

check_installation() {
    local tool=$1
    local command=$2
    if command_exists "$command"; then
        echo -e "${GREEN}✓${NC} $tool: $($command --version 2>/dev/null | head -1 || echo "OK")"
    else
        echo -e "${RED}✗${NC} $tool: NÃO INSTALADO"
    fi
}

check_installation "Java 17" "java"
check_installation "Java Compiler" "javac"
check_installation "Maven" "mvn"
check_installation "Node.js" "node"
check_installation "npm" "npm"
check_installation "Angular CLI" "ng"
check_installation "Docker" "docker"
check_installation "Docker Compose (plugin)" "docker compose"

echo
echo "============================================="
echo "          INSTALAÇÃO CONCLUÍDA!"
echo "============================================="
log_success "Todos os componentes foram instalados com sucesso!"
echo
log_info "Próximos passos:"
echo "1. Faça logout e login novamente para carregar as variáveis de ambiente"
echo "2. Clone o repositório do projeto:"
echo "   git clone <seu-repositorio>"
echo "3. Execute a aplicação com Docker Compose:"
echo "   cd bip-teste-integrado/"
echo "   docker compose up --build"
echo
log_warning "Importante: Reinicie a sessão ou execute: source /etc/profile"
