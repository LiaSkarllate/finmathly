from diagram_kit import CLUSTER, INSTANCE, LINE, MUTED, POD, add, arrow, box, icon, text
from diagram_kit import save, start

# The grid of the architecture diagrams is described in diagram_kit.py.
WIDTH, HEIGHT = 1300, 609
start(WIDTH, HEIGHT)


def labeled_icon(name, x, y, size, title, detail):
    icon(name, x, y, size)
    text(x + size / 2, y + size + 18, title, weight="bold", anchor="middle")
    text(x + size / 2, y + size + 34, detail, size=12, color=MUTED, anchor="middle")


def pod(x, y, title, detail, icon_name="k8s/compute/pod"):
    box(x, y, 220, 44, POD, fill="#ffffff", width=1.2, radius=6)
    icon(icon_name, x + 8, y + 8, 28)
    text(x + 44, y + 19, title, size=12, weight="bold")
    text(x + 44, y + 35, detail, size=11, color=MUTED)


box(30, 30, 1070, 464, INSTANCE, width=2.2, radius=6)
text(44, 50, "Machine of the developer", size=12, weight="bold", color=INSTANCE)

labeled_icon("onprem/client/user", 93, 74, 64, "Developer", "browser or API client")

box(320, 60, 760, 414, CLUSTER, width=1.8)
icon("onprem/container/k3s", 330, 67, 20)
text(356, 82, "k3s, single node", size=12, weight="bold", color=CLUSTER)

arrow([(161, 100), (712, 100), (712, 178)])
text(580, 94, "fetches frontend files", size=12, color=MUTED, anchor="middle", halo=True)
arrow([(161, 114), (688, 114), (688, 178)])
text(580, 130, "calls the API", size=12, color=MUTED, anchor="middle", halo=True)

# The two (2) arrows to Keycloak leave below the developer, apart from the
# two (2) that go to Traefik.
arrow([(145, 182), (145, 194), (338, 194)])
text(246, 188, "obtains a token", size=12, color=MUTED, anchor="middle", halo=True)
arrow([(105, 182), (105, 210), (338, 210)])
text(246, 226, "signs in", size=12, color=MUTED, anchor="middle", halo=True)

pod(340, 180, "Keycloak", "identity provider", "general/saml-token")

icon("onprem/network/traefik", 678, 180, 44)
text(732, 198, "Traefik", weight="bold")
text(732, 216, "ingress controller", size=12, color=MUTED)
text(825, 246, "routes by domain and URL path", size=11, color=MUTED, anchor="middle", halo=True)
add(f'<polyline points="700,224 700,252" fill="none" stroke="{LINE}" stroke-width="1.6"/>')
add(f'<polyline points="450,252 950,252" fill="none" stroke="{LINE}" stroke-width="1.6"/>')
arrow([(450, 252), (450, 278)])
arrow([(700, 252), (700, 278)])
arrow([(950, 252), (950, 278)])

pod(340, 280, "frontend", "React")
pod(590, 280, "registry service", "pod · only 1")
pod(840, 280, "calculation service", "pod · only 1")

pod(340, 410, "PostgreSQL", "in place of RDS", "onprem/database/postgresql")
pod(590, 410, "ElasticMQ", "in place of SQS")
pod(840, 410, "DynamoDB local", "in place of DynamoDB", "database/dynamodb")
arrow([(630, 324), (630, 380), (450, 380), (450, 408)])
text(540, 373, "writes", size=11, color=MUTED, anchor="middle", halo=True)
arrow([(730, 324), (730, 408)])
text(722, 370, "publishes", size=11, color=MUTED, anchor="end", halo=True)
arrow([(880, 324), (880, 366), (770, 366), (770, 408)])
text(825, 359, "consumes", size=11, color=MUTED, anchor="middle", halo=True)
arrow([(970, 324), (970, 408)])
text(978, 370, "reads and writes", size=11, color=MUTED, halo=True)

labeled_icon("programming/framework/react", 101, 271, 48, "frontend/", "built by Vite")
labeled_icon("programming/language/java", 101, 391, 48, "backend/", "built by Maven")
add(f'<polyline points="153,295 196,295 196,415 153,415" fill="none" stroke="{LINE}" stroke-width="1.6" '
    'stroke-dasharray="6 5"/>')
arrow([(196, 355), (318, 355)], dash=True)
text(257, 371, "Docker builds the", size=11, color=MUTED, anchor="middle", halo=True)
text(257, 384, "images of finmathly", size=11, color=MUTED, anchor="middle", halo=True)

icon("onprem/container/docker", 1194, 52, 56)
text(1222, 126, "Docker Hub", weight="bold", anchor="middle")
text(1222, 143, "and Quay", weight="bold", anchor="middle")
text(1222, 160, "public registries", size=12, color=MUTED, anchor="middle")
arrow([(1101, 80), (1192, 80)], dash=True)
text(1140, 70, "pulls images", size=11, color=MUTED, anchor="middle", halo=True)

box(30, 509, 1070, 70, "#c3c9d0", width=1.2, radius=6)
text(48, 531, "Legend", size=12, weight="bold")
arrow([(130, 527), (170, 527)])
text(180, 531, "request or data flow", size=12, color=MUTED)
arrow([(370, 527), (410, 527)], dash=True)
text(420, 531, "software delivery", size=12, color=MUTED)
swatches = (("Kubernetes cluster", CLUSTER, "none"), ("Node", INSTANCE, "none"),
            ("Kubernetes pod", POD, "#ffffff"))
x = 48
for label, color, fill in swatches:
    box(x, 549, 30, 16, color, width=1.4, radius=3, fill=fill)
    text(x + 38, 561, label, size=12, color=MUTED)
    x += 38 + round(6.2 * len(label)) + 28

save("architecture-local.svg")
