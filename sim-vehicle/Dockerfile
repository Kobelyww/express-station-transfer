FROM python:3.11-slim
WORKDIR /app
COPY simulator.py .
ENV API_BASE=http://backend:8080/api/v1
ENV REPORT_INTERVAL=5
CMD ["python", "-u", "simulator.py"]
