module.exports = {
  apps: [
    {
      name: 'my-spring-boot-app',
      script: 'mvn',
      args: 'spring-boot:run',
      cwd: '/home/inf226.981.4d/DP1_4-D/springboot-backend', // Reemplaza con la ruta a tu proyecto
      interpreter: 'bash',
      env: {
        NODE_ENV: 'development',
      },
      env_production: {
        NODE_ENV: 'production',
      },
    },
  ],
};
