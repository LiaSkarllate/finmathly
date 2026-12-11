# The image of the frontend: a web server with the files that yarn build
# made, so build them first, with yarn build in frontend/. The settings of
# the web server and the file config.js belong to each environment, which
# mounts its own over those of the image (README 3.5.6).
FROM nginx:1.30.8-alpine

COPY dist/ /usr/share/nginx/html/

EXPOSE 80
