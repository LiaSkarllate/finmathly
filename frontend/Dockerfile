# The image of the frontend: a web server with the files that yarn build
# made, so build them first, with yarn build in frontend/. The file config.js
# belongs to each environment, which mounts its own over that of the image
# (README 3.5.6).
FROM nginx:1.30.8-alpine

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY dist/ /usr/share/nginx/html/

EXPOSE 80
