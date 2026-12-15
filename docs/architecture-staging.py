from diagram_kit import (CLOUD, CLUSTER, INSTANCE, LINE, MUTED, POD, PUBLIC, REGION, VPC, ZONE, add, arrow, box, icon,
                         text)
from diagram_kit import save, start

# The grid of the architecture diagrams is described in diagram_kit.py.
WIDTH, HEIGHT = 1670, 815
start(WIDTH, HEIGHT)
DASH = 'stroke-dasharray="6 5"'


def labeled_icon(name, x, y, size, title, detail):
    icon(name, x, y, size)
    text(x + size / 2, y + size + 18, title, weight="bold", anchor="middle")
    text(x + size / 2, y + size + 34, detail, size=12, color=MUTED, anchor="middle")


def pod(x, y, title, detail, icon_name="k8s/compute/pod"):
    box(x, y, 220, 44, POD, fill="#ffffff", width=1.2, radius=6)
    icon(icon_name, x + 8, y + 8, 28)
    text(x + 44, y + 19, title, size=12, weight="bold")
    text(x + 44, y + 35, detail, size=11, color=MUTED)


labeled_icon("general/users", 60, 58, 64, "Users", "browser")
labeled_icon("general/traditional-server", 60, 200, 64, "Bank systems", "API client")
labeled_icon("general/saml-token", 64, 372, 56, "Keycloak", "identity provider")
arrow([(58, 90), (30, 90), (30, 400), (62, 400)])
text(36, 184, "signs in", size=11, color=MUTED, halo=True)
arrow([(92, 308), (92, 370)])
text(100, 343, "obtains a token", size=11, color=MUTED, halo=True)

box(200, 30, 1300, 670, CLOUD, width=2.2, radius=6)
box(220, 50, 1260, 630, REGION, dash=True)
text(234, 70, "us-east-1 · North Virginia", weight="bold", color=REGION)

arrow([(126, 90), (712, 90), (712, 124)])
text(540, 84, "fetches frontend files", size=12, color=MUTED, anchor="middle", halo=True)
arrow([(126, 104), (688, 104), (688, 124)])
add(f'<polyline points="124,232 160,232 160,104" fill="none" stroke="{LINE}" stroke-width="1.6"/>')
text(540, 120, "calls the API", size=12, color=MUTED, anchor="middle", halo=True)

box(240, 150, 920, 510, VPC)
text(254, 170, "10.1.0.0/16", weight="bold", color=VPC)
box(260, 180, 880, 460, ZONE, dash=True)
text(274, 200, "us-east-1a", weight="bold", color=ZONE)
box(280, 210, 840, 410, PUBLIC, fill="#f4f8ea")
text(294, 230, "10.1.1.0/24", weight="bold", color=PUBLIC)
box(300, 240, 800, 360, INSTANCE, fill="#ffffff")
icon("compute/ec2-instance", 310, 244, 20)
text(336, 259, "EC2 instance · t4g.medium", size=12, weight="bold", color=INSTANCE)
box(320, 270, 760, 310, CLUSTER, width=1.8)
icon("onprem/container/k3s", 330, 277, 20)
text(356, 292, "k3s, single node", size=12, weight="bold", color=CLUSTER)

icon("network/internet-gateway", 676, 126, 48)
text(666, 142, "Internet Gateway", weight="bold", anchor="end")

arrow([(700, 176), (700, 294)])
arrow([(684, 240), (684, 176)], dash=True)
text(676, 199, "pulls images", size=11, color=MUTED, anchor="end", halo=True)
arrow([(716, 240), (716, 176)], dash=True)
text(724, 199, "fetches commands", size=11, color=MUTED, halo=True)

icon("onprem/network/traefik", 678, 296, 44)
text(732, 314, "Traefik", weight="bold")
text(732, 332, "ingress controller", size=12, color=MUTED)
text(825, 352, "routes by domain and URL path", size=11, color=MUTED, anchor="middle", halo=True)
add(f'<polyline points="700,340 700,358" fill="none" stroke="{LINE}" stroke-width="1.6"/>')
add(f'<polyline points="450,358 950,358" fill="none" stroke="{LINE}" stroke-width="1.6"/>')
arrow([(450, 358), (450, 384)])
arrow([(700, 358), (700, 384)])
arrow([(950, 358), (950, 384)])

pod(340, 386, "frontend", "React")
pod(590, 386, "registry service", "pod · only 1")
pod(840, 386, "calculation service", "pod · only 1")

pod(340, 516, "PostgreSQL", "in place of RDS", "onprem/database/postgresql")
pod(590, 516, "ElasticMQ", "in place of SQS")
pod(840, 516, "DynamoDB local", "in place of DynamoDB", "database/dynamodb")
arrow([(630, 430), (630, 486), (450, 486), (450, 514)])
text(540, 479, "writes", size=11, color=MUTED, anchor="middle", halo=True)
arrow([(730, 430), (730, 514)])
text(722, 476, "publishes", size=11, color=MUTED, anchor="end", halo=True)
arrow([(880, 430), (880, 472), (770, 472), (770, 514)])
text(825, 465, "consumes", size=11, color=MUTED, anchor="middle", halo=True)
arrow([(970, 430), (970, 514)])
text(978, 476, "reads and writes", size=11, color=MUTED, halo=True)

labeled_icon("compute/ec2-container-registry", 1250, 230, 56, "Amazon ECR", "images, tag staging")
labeled_icon("management/systems-manager-run-command", 1250, 430, 56, "AWS Systems Manager", "Run Command")
labeled_icon("onprem/container/docker", 1560, 52, 56, "Docker Hub", "public registry")
labeled_icon("onprem/ci/github-actions", 1560, 330, 56, "GitHub Actions", "CI/CD workflows")

# What the instance fetches leaves through the Internet Gateway on one
# line, which then reaches each of the three (3) places.
add(f'<polyline points="726,138 1185,138" fill="none" stroke="{LINE}" stroke-width="1.6" {DASH}/>')
arrow([(1185, 138), (1185, 80), (1558, 80)], dash=True)
arrow([(1185, 138), (1185, 258), (1248, 258)], dash=True)
arrow([(1185, 258), (1185, 458), (1248, 458)], dash=True)

add(f'<polyline points="1558,358 1440,358" fill="none" stroke="{LINE}" stroke-width="1.6" {DASH}/>')
arrow([(1440, 358), (1440, 258), (1308, 258)], dash=True)
text(1374, 250, "publishes images", size=11, color=MUTED, anchor="middle", halo=True)
arrow([(1440, 358), (1440, 458), (1308, 458)], dash=True)
text(1374, 450, "starts rollouts", size=11, color=MUTED, anchor="middle", halo=True)

box(200, 715, 1300, 70, "#c3c9d0", width=1.2, radius=6)
text(218, 737, "Legend", size=12, weight="bold")
arrow([(300, 733), (340, 733)])
text(350, 737, "request or data flow", size=12, color=MUTED)
arrow([(540, 733), (580, 733)], dash=True)
text(590, 737, "software delivery", size=12, color=MUTED)
swatches = (("AWS Cloud", CLOUD, False, "none"), ("Region", REGION, True, "none"), ("VPC", VPC, False, "none"),
            ("Availability zone", ZONE, True, "none"), ("Public subnet", PUBLIC, False, "#f4f8ea"),
            ("Kubernetes cluster", CLUSTER, False, "none"), ("Node", INSTANCE, False, "none"),
            ("Kubernetes pod", POD, False, "#ffffff"))
x = 218
for label, color, dashed, fill in swatches:
    box(x, 755, 30, 16, color, dash=dashed, width=1.4, radius=3, fill=fill)
    text(x + 38, 767, label, size=12, color=MUTED)
    x += 38 + round(6.2 * len(label)) + 28

save("architecture-staging.svg")
