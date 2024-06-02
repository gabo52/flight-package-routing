module.exports = {
    apps: [
      {
        name: 'frontend',
        script: 'npm',
        args: 'run dev',
        cwd: '/react-frontend',
      },
      {
        name: 'backend',
        script: 'mvn',
        args: 'spring-boot:run',
        cwd: '/springboot-backend',
      }
    ]
  };
  