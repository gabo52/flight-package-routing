module.exports = {
    apps: [
      {
        name: 'frontend',
        script: 'bash',
        args: '-c "npm run build && npm run dev"',
        cwd: '/home/inf226.981.4d/DP1_4-D/react-frontend',
        exec_mode: 'fork',
      },
      {
        name: 'backend',
        script: 'bash',
        args: '-c "mvn clean install && mvn spring-boot:run"',
        cwd: '/home/inf226.981.4d/DP1_4-D/springboot-backend',
        exec_mode: 'fork',
      }
    ]
  };
  