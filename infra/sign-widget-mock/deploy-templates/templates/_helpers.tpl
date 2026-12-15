{{/*
Expand the name of the chart.
*/}}
{{- define "sign-widget-mock.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" }}
{{- end }}

{{/*
Create a default fully qualified app name.
We truncate at 63 chars because some Kubernetes name fields are limited to this (by the DNS naming spec).
If release name contains chart name it will be used as a full name.
*/}}
{{- define "sign-widget-mock.fullname" -}}
{{- if .Values.fullnameOverride }}
{{- .Values.fullnameOverride | trunc 63 | trimSuffix "-" }}
{{- else }}
{{- $name := default .Chart.Name .Values.nameOverride }}
{{- if contains $name .Release.Name }}
{{- .Release.Name | trunc 63 | trimSuffix "-" }}
{{- else }}
{{- printf "%s-%s" .Release.Name $name | trunc 63 | trimSuffix "-" }}
{{- end }}
{{- end }}
{{- end }}

{{/*
Create chart name and version as used by the chart label.
*/}}
{{- define "sign-widget-mock.chart" -}}
{{- printf "%s-%s" .Chart.Name .Chart.Version | replace "+" "_" | trunc 63 | trimSuffix "-" }}
{{- end }}

{{- define "sign-widget-mock.metaLabels" -}}
app.kubernetes.io/name: {{ template "sign-widget-mock.name" . }}
helm.sh/chart: {{ template "sign-widget-mock.chart" . }}
app.kubernetes.io/instance: "{{ .Release.Name }}"
app.kubernetes.io/managed-by: "{{ .Release.Service }}"
app.kubernetes.io/version: {{ .Chart.AppVersion | quote }}
app.kubernetes.io/component: app
app: "{{ .Chart.Name }}"
{{- end -}}

{{- define "replaceWithChartFullName" -}}
{{- $replaceString := .replaceString }}
{{- $root := .root }}
{{- tpl $replaceString $root | replace "CHART-FULLNAME" (include "sign-widget-mock.fullname" $root) }}
{{- end -}}

{{- define "sign-widget-mock.volumeMounts" -}}
{{- range .Values.configMaps }}
- name: {{ include "replaceWithChartFullName" (dict "replaceString" .name "root" $) }}
  mountPath: {{ tpl .mountPath $ }}
  {{- if .subPath }}
  subPath: {{ tpl .subPath $ }}
  {{- end }}
{{- end }}
{{- range .Values.secrets }}
- name: {{ include "replaceWithChartFullName" (dict "replaceString" .name "root" $) }}
  mountPath: {{ tpl .mountPath $ }}
  {{- if .subPath }}
  subPath: {{ tpl .subPath $ }}
  {{- end }}
{{- end }}
{{- end -}}

{{- define "sign-widget-mock.volumes" -}}
{{- range .Values.configMaps }}
- name: {{ include "replaceWithChartFullName" (dict "replaceString" .name "root" $) }}
  configMap:
    name: {{ include "replaceWithChartFullName" (dict "replaceString" .name "root" $) }}
{{- end }}
{{- range .Values.secrets }}
- name: {{ include "replaceWithChartFullName" (dict "replaceString" .name "root" $) }}
  secret:
    secretName: {{ tpl .name $ }}
{{- end }}
{{- end -}}

{{- define "sign-widget-mock.nginx.indexSettings" -}}
{{ printf "%s %s%s" "root" .Values.nginx.webroot ";" }}
{{ printf "%s %s%s" "index" .Values.nginx.index ";" }}
{{- end }}

{{- define "sign-widget-mock.nginx.disableCacheSettings" -}}
{{- if .Values.nginx.disableCache.files }}
{{- $files := list }}
{{- range .Values.nginx.disableCache.files }}
  {{- $files = append $files . }}
{{- end }}
location ~* ({{ $files | join "|"  }})$ {
    {{- (include "sign-widget-mock.nginx.indexSettings" .) | nindent 4 }}
    add_header Cache-control {{ .Values.nginx.disableCache.cacheControlHeaderValue | quote }};
}
{{- end }}
{{- end }}

{{- define "admin-routes.whitelist.cidr" -}}
{{- if .Values.global }}
{{- if .Values.global.whiteListIP }}
{{- .Values.global.whiteListIP.adminRoutes }}
{{- end }}
{{- end }}
{{- end -}}

{{- define "admin-routes.whitelist.annotation" -}}
haproxy.router.openshift.io/ip_whitelist: {{ (include "admin-routes.whitelist.cidr" . | default "0.0.0.0/0") | quote }}
{{- end -}}
