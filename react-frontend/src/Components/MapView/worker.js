self.onmessage = function (event) {
  const { trayectorias } = event.data;

  const positions = trayectorias.map(
    ({
      latitudOrigen,
      longitudOrigen,
      latitudDestino,
      longitudDestino,
      inicio,
      fin,
    }) => {
      const intermediatePositions = [];
      const startTime = new Date(`${inicio}`).getTime();
      const endTime = new Date(`${fin}`).getTime();
      const totalTime = (endTime - startTime) / 1000; // Convertir milisegundos a segundos

      for (
        let t = 0;
        t <= totalTime;
        t += Math.max(1, Math.floor(totalTime / 1000))
      ) {
        const percentage = t / totalTime;
        const lat =
          latitudOrigen + (latitudDestino - latitudOrigen) * percentage;
        const lng =
          longitudOrigen + (longitudDestino - longitudOrigen) * percentage;
        intermediatePositions.push([lat, lng]);
      }

      return intermediatePositions;
    }
  );

  self.postMessage(positions);
};
