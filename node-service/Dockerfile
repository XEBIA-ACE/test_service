# ============================================================
# E-commerce Notification Service — Dockerfile
# ============================================================
# Produces a lean production image using the official Node.js
# Alpine variant. Only production dependencies are installed.
# ============================================================

FROM node:20-alpine

LABEL maintainer="ecommerce-platform"
LABEL description="E-commerce Notification Service"

# Install curl for health checks (Alpine uses apk)
RUN apk add --no-cache curl

# Create a non-root user for security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# Copy dependency manifests first to leverage Docker layer caching.
# The node_modules layer is only rebuilt when package*.json changes.
COPY package*.json ./

# Install only production dependencies (omit devDependencies)
RUN npm ci --only=production && npm cache clean --force

# Copy application source code
COPY src/ src/

# Change ownership to the non-root user
RUN chown -R appuser:appgroup /app

# Switch to non-root user
USER appuser

# Expose the service port
EXPOSE 3001

# Health check — relies on the /health endpoint defined in src/index.js
HEALTHCHECK --interval=30s --timeout=10s --start-period=30s --retries=3 \
  CMD curl -f http://localhost:3001/health || exit 1

# Start the application
CMD ["node", "src/index.js"]
