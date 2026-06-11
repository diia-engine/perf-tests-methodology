FROM nginx:stable-alpine

RUN rm -rf /usr/share/nginx/html/*

COPY ./build /usr/share/nginx/html

EXPOSE 8080

ENTRYPOINT ["nginx", "-g", "daemon off;"]