from diagram_kit import (CHIP, CLOUD, CLUSTER, INSTANCE, LINE, MUTED, POD, PRIVATE, PUBLIC, QUERY, REGION,
                         REGISTRATION, SCALING, SHARED, VPC, ZONE, add, arrow, badge, box, icon, node, save, start,
                         text)

# The grid of the architecture diagrams is described in diagram_kit.py.
WIDTH, HEIGHT = 1950, 1093
start(WIDTH, HEIGHT)
add('<g transform="translate(0, 14)">')
DASH = 'stroke-dasharray="6 5"'

icon("general/users", 60, 58, 64)
text(92, 140, "Users", anchor="middle", weight="bold")
text(92, 156, "browser", size=12, color=MUTED, anchor="middle")
icon("general/traditional-server", 60, 200, 64)
text(92, 282, "Bank systems", anchor="middle", weight="bold")
text(92, 298, "API client", size=12, color=MUTED, anchor="middle")
icon("general/saml-token", 64, 372, 56)
text(92, 446, "Keycloak", anchor="middle", weight="bold")
text(92, 462, "identity provider", size=12, color=MUTED, anchor="middle")
arrow([(58, 90), (30, 90), (30, 400), (62, 400)])
text(36, 184, "signs in", size=11, color=MUTED, halo=True)
arrow([(92, 308), (92, 370)])
text(100, 343, "obtains a token", size=11, color=MUTED, halo=True)
box(200, 30, 1556, 934, CLOUD, width=2.2, radius=6)

icon("network/cloudfront", 240, 62, 56)
text(268, 136, "Amazon CloudFront", weight="bold", anchor="middle")
text(268, 152, "Edge locations", size=12, color=MUTED, anchor="middle")
arrow([(126, 90), (238, 90)])
text(162, 70, "fetches", size=11, color=MUTED, anchor="middle", halo=True)
text(162, 83, "frontend files", size=11, color=MUTED, anchor="middle", halo=True)
arrow([(302, 90), (1452, 90), (1452, 302)])
text(880, 82, "fetches frontend files", size=12, color=MUTED, anchor="middle")

box(220, 190, 1516, 754, REGION, dash=True)
text(234, 210, "us-east-1 · North Virginia", weight="bold", color=REGION)

node("storage/simple-storage-service-s3", 1436, 304, "Amazon S3", ["React"], size=56, label_dx=68)
node("integration/simple-queue-service-sqs", 1436, 474, "Amazon SQS", ["security and index value snapshots"], size=56,
     label_dx=68)
node("compute/ec2-container-registry", 1436, 644, "Amazon ECR", ["images, tag production"], size=56, label_dx=68)
node("database/dynamodb", 1436, 814, "Amazon DynamoDB", ["on-demand"], size=56, label_dx=68)

box(240, 250, 1136, 674, VPC)
text(254, 270, "10.0.0.0/16", weight="bold", color=VPC)
icon("network/internet-gateway", 784, 226, 48)
text(842, 246, "Internet Gateway", weight="bold")

for zone, zx, public_cidr, private_cidr in (("a", 260, "10.0.1.0/24", "10.0.2.0/24"),
                                           ("b", 928, "10.0.3.0/24", "10.0.4.0/24")):
    box(zx, 280, 428, 624, ZONE, dash=True)
    text(zx + 14, 300, f"us-east-1{zone}", weight="bold", color=ZONE)

    sx = zx + 20
    box(sx, 310, 388, 100, PUBLIC, fill="#f4f8ea")
    text(sx + 14, 330, public_cidr, weight="bold", color=PUBLIC)
    # The gateway sits at the same place in both zones, with its name on
    # its left, clear of the lines that leave it on the right in zone b.
    node("network/nat-gateway", sx + 134, 344, f"NAT Gateway {zone}", ["1 public IP"], anchor="end")

    box(sx, 490, 388, 394, PRIVATE, fill="#e9f7f7")
    text(sx + 14, 510, private_cidr, weight="bold", color=PRIVATE)

    role = "primary" if zone == "a" else "standby"
    node("database/rds-postgresql-instance", 334 if zone == "a" else 968, 820, "Amazon RDS for PostgreSQL",
         [f"{role} · db.t4g.micro"], size=44, label_dx=54)

box(300, 520, 1016, 252, CLUSTER, width=1.8)
icon("compute/elastic-kubernetes-service", 310, 527, 16)
text(332, 540, "Amazon EKS", size=12, weight="bold", color=CLUSTER)
box(320, 550, 976, 202, SCALING, dash=True)
text(334, 570, "EKS Auto Mode · both zones", size=11, weight="bold", color=SCALING)


def pod(x, y, title, detail, stacked=False):
    if stacked:
        box(x + 6, y - 6, 228, 44, POD, fill="#ffffff", width=1.2, radius=6)
    box(x, y, 228, 44, POD, fill="#ffffff", width=1.2, radius=6)
    icon("k8s/compute/pod", x + 8, y + 8, 28)
    text(x + 44, y + 19, title, size=12, weight="bold")
    text(x + 44, y + 35, detail, size=11, color=MUTED)


# Each instance keeps a channel for the lines that leave its pods, on the
# left in zone a and on the right in zone b, with 16 px between a line and
# what runs beside it.
for ix, px in ((340, 372), (968, 1000)):
    box(ix, 580, 308, 152, INSTANCE, fill="#ffffff")
    icon("compute/ec2-instance", ix + 10, 584, 20)
    text(ix + 36, 599, "EC2 instance · t4g.medium", size=12, weight="bold", color=INSTANCE)
    pod(px, 610, "registry service", "pods · 1 or 2 per zone")
    pod(px, 668, "calculation service", "pods · 2 to 4 per zone", stacked=True)

icon("network/elb-application-load-balancer", 784, 330, 48)
text(808, 396, "Application", size=12, weight="bold", anchor="middle")
text(808, 410, "Load Balancer", size=12, weight="bold", anchor="middle")
box(708, 422, 200, 34, CHIP, fill="#f3f4f6", width=1.2, radius=6)
text(808, 443, "registry service", size=11, weight="bold", anchor="middle")
box(740, 466, 136, 34, CHIP, fill="#f3f4f6", width=1.2, radius=6)
text(808, 487, "calculation service", size=11, weight="bold", anchor="middle")

arrow([(124, 110), (160, 110), (160, 168), (808, 168), (808, 224)])
add(f'<polyline points="124,232 160,232 160,168" fill="none" stroke="{LINE}" stroke-width="1.6"/>')
badge(1, 420, 168, SHARED)
text(440, 162, "calls the API", size=12, color=MUTED)
arrow([(808, 274), (808, 328)])
badge(2, 808, 298, SHARED)
text(826, 302, "enters the VPC", size=12, color=MUTED, halo=True)

arrow([(726, 456), (726, 632), (602, 632)])
arrow([(890, 456), (890, 632), (998, 632)])
badge(3, 704, 632, REGISTRATION, r=10)
badge(3, 912, 632, REGISTRATION, r=10)
text(808, 636, "routes registrations", size=11, color=MUTED, anchor="middle", halo=True)
arrow([(750, 500), (750, 690), (608, 690)])
arrow([(866, 500), (866, 690), (998, 690)])
badge(8, 726, 690, QUERY, r=10)
badge(8, 890, 690, QUERY, r=10)
text(808, 694, "routes price queries", size=11, color=MUTED, anchor="middle", halo=True)

arrow([(372, 632), (356, 632), (356, 818)])
badge(4, 356, 788, REGISTRATION)
text(374, 792, "writes", size=11, color=MUTED, halo=True)
arrow([(578, 842), (966, 842)])
text(776, 835, "replicates synchronously", size=11, color=MUTED, anchor="middle", halo=True)

# The three (3) lines that go up to the gateway turn left in the band
# between the public and the private subnet, 21 px apart.
arrow([(1228, 580), (1228, 474), (1092, 474), (1092, 394)], dash=True)
text(1160, 468, "pulls images", size=11, color=MUTED, anchor="middle")
arrow([(1228, 632), (1244, 632), (1244, 453), (1106, 453), (1106, 394)])
badge(5, 1222, 453, REGISTRATION, r=10)
text(1206, 447, "publishes", size=11, color=MUTED, anchor="end")
arrow([(1234, 690), (1260, 690), (1260, 432), (1120, 432), (1120, 394)])
badge(6, 1142, 432, REGISTRATION, r=10)
text(1158, 426, "consumes", size=11, color=MUTED)
arrow([(1129, 360), (1416, 360), (1416, 502), (1434, 502)])
arrow([(1129, 376), (1396, 376), (1396, 672), (1434, 672)], dash=True)

arrow([(1260, 690), (1260, 842), (1354, 842)])
icon("network/endpoint", 1356, 822, 40)
text(1382, 876, "gateway", size=11, color=MUTED, halo=True)
text(1382, 889, "endpoint", size=11, color=MUTED, halo=True)
arrow([(1396, 842), (1434, 842)])
badge(9, 1260, 792, QUERY)
text(1246, 796, "reads", size=11, color=MUTED, anchor="end", halo=True)
badge(7, 1260, 818, REGISTRATION)
text(1246, 822, "writes", size=11, color=MUTED, anchor="end", halo=True)

icon("onprem/ci/github-actions", 1836, 480, 56)
text(1864, 554, "GitHub Actions", weight="bold", anchor="middle")
text(1864, 570, "CI/CD workflows", size=12, color=MUTED, anchor="middle")
add(f'<polyline points="1834,508 1796,508" fill="none" stroke="{LINE}" stroke-width="1.6" {DASH}/>')
add(f'<polyline points="1796,280 1796,736" fill="none" stroke="{LINE}" stroke-width="1.6" {DASH}/>')
arrow([(1796, 280), (1796, 20), (268, 20), (268, 60)], dash=True)
text(1000, 15, "invalidates cached files", size=11, color=MUTED, anchor="middle", halo=True)
arrow([(1796, 280), (1476, 280), (1476, 302)], dash=True)
text(1636, 274, "copies frontend files", size=11, color=MUTED, anchor="middle", halo=True)
arrow([(1796, 620), (1464, 620), (1464, 642)], dash=True)
text(1630, 614, "publishes images", size=11, color=MUTED, anchor="middle", halo=True)
arrow([(1796, 736), (1318, 736)], dash=True)
text(1557, 730, "starts rollouts", size=11, color=MUTED, anchor="middle", halo=True)

box(200, 979, 1556, 70, "#c3c9d0", width=1.2, radius=6)
text(218, 1001, "Legend", size=12, weight="bold")
arrow([(300, 997), (340, 997)])
text(350, 1001, "request or data flow", size=12, color=MUTED)
arrow([(540, 997), (580, 997)], dash=True)
text(590, 1001, "software delivery", size=12, color=MUTED)
x = 790
for n, color, label in ((1, SHARED, "both paths"), (3, REGISTRATION, "registration"), (8, QUERY, "price query")):
    badge(n, x, 997, color, r=9)
    text(x + 17, 1001, label, size=12, color=MUTED)
    x += 17 + round(6.2 * len(label)) + 40
swatches = (("AWS Cloud", CLOUD, False), ("Region", REGION, True), ("VPC", VPC, False), ("Availability zone", ZONE, True),
            ("Public subnet", PUBLIC, False), ("Private subnet", PRIVATE, False), ("Kubernetes cluster", CLUSTER, False),
            ("Node pool", SCALING, True), ("Node", INSTANCE, False), ("Kubernetes pod", POD, False), ("Target group", CHIP, False))
chip_fills = {"Kubernetes pod": "#ffffff", "Target group": "#f3f4f6", "Public subnet": "#f4f8ea",
              "Private subnet": "#e9f7f7"}
x = 218
for label, color, dashed in swatches:
    box(x, 1019, 30, 16, color, dash=dashed, width=1.4, radius=3, fill=chip_fills.get(label, "none"))
    text(x + 38, 1031, label, size=12, color=MUTED)
    x += 38 + round(6.2 * len(label)) + 28

add("</g>")
save("architecture-production.svg")
