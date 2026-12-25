# Cloud Provider CLI Cheatsheet (`deploy/self-host/cloud-init.yaml`)

Copy-paste CLI one-liners (no Terraform) to launch one **Ubuntu 24.04 LTS (2 GB RAM)** VM with [`cloud-init.yaml`](cloud-init.yaml) and open **only inbound TCP `22`, `80`, and `443`**.

Run these commands from the repository root (`aya-school/`), replacing placeholder SSH key names, CIDRs, regions, and compartment/subnet IDs for your account.

---

## 1. AWS EC2 (`aws`) — `t4g.small` (2 GB ARM64)

```bash
export AWS_REGION="${AWS_REGION:-ap-south-1}"
export MY_SSH_CIDR="${MY_SSH_CIDR:-$(curl -fsS https://checkip.amazonaws.com)/32}"
SG_ID=$(aws ec2 create-security-group --region "$AWS_REGION" --group-name aya-school-sg --description "Aya School HTTP/HTTPS/SSH" --query GroupId --output text)
aws ec2 authorize-security-group-ingress --region "$AWS_REGION" --group-id "$SG_ID" --ip-permissions \
  "IpProtocol=tcp,FromPort=22,ToPort=22,IpRanges=[{CidrIp=${MY_SSH_CIDR}}]" \
  "IpProtocol=tcp,FromPort=80,ToPort=80,IpRanges=[{CidrIp=0.0.0.0/0}]" \
  "IpProtocol=tcp,FromPort=443,ToPort=443,IpRanges=[{CidrIp=0.0.0.0/0}]"
aws ec2 run-instances --region "$AWS_REGION" \
  --image-id resolve:ssm:/aws/service/canonical/ubuntu/server/24.04/stable/current/arm64/hvm/ebs-gp3/ami-id \
  --instance-type t4g.small --key-name "<YOUR_KEY_PAIR>" --security-group-ids "$SG_ID" \
  --block-device-mappings '[{"DeviceName":"/dev/sda1","Ebs":{"VolumeSize":20,"VolumeType":"gp3"}}]' \
  --user-data file://deploy/self-host/cloud-init.yaml \
  --tag-specifications 'ResourceType=instance,Tags=[{Key=Name,Value=aya-school}]'
```

---

## 2. Google Cloud (`gcloud`) — `e2-small` (2 GB)

> **GCP metadata rule:** `#cloud-config` **must** use metadata key `user-data`. Do **not** use `startup-script` (GCP executes `startup-script` as raw bash and ignores `#cloud-config` directives).

```bash
export GCP_ZONE="${GCP_ZONE:-asia-south1-a}"
export MY_SSH_CIDR="${MY_SSH_CIDR:-$(curl -fsS https://checkip.amazonaws.com)/32}"
gcloud compute firewall-rules create aya-allow-web --allow tcp:80,tcp:443 --target-tags aya-school --source-ranges 0.0.0.0/0
gcloud compute firewall-rules create aya-allow-ssh --allow tcp:22 --target-tags aya-school --source-ranges "${MY_SSH_CIDR}"
gcloud compute instances create aya-school --zone="$GCP_ZONE" --machine-type=e2-small \
  --image-family=ubuntu-2404-lts-amd64 --image-project=ubuntu-os-cloud --boot-disk-size=20GB \
  --tags=aya-school --metadata-from-file=user-data=deploy/self-host/cloud-init.yaml
```

---

## 3. Microsoft Azure (`az`) — `Standard_B1ms` (2 GB)

```bash
export AZ_RG="${AZ_RG:-aya-school-rg}" AZ_LOC="${AZ_LOC:-centralindia}"
export MY_SSH_CIDR="${MY_SSH_CIDR:-$(curl -fsS https://checkip.amazonaws.com)/32}"
az group create --name "$AZ_RG" --location "$AZ_LOC"
az network nsg create --resource-group "$AZ_RG" --name aya-school-nsg
az network nsg rule create -g "$AZ_RG" --nsg-name aya-school-nsg -n allow-ssh --priority 1000 --protocol Tcp --destination-port-ranges 22 --source-address-prefixes "$MY_SSH_CIDR" --access Allow
az network nsg rule create -g "$AZ_RG" --nsg-name aya-school-nsg -n allow-http-https --priority 1010 --protocol Tcp --destination-port-ranges 80 443 --source-address-prefixes '*' --access Allow
az vm create --resource-group "$AZ_RG" --name aya-school --image Ubuntu2404 --size Standard_B1ms \
  --os-disk-size-gb 30 --nsg aya-school-nsg --admin-username azureuser --generate-ssh-keys \
  --custom-data deploy/self-host/cloud-init.yaml
```

---

## 4. Oracle Cloud (`oci`) — `VM.Standard.A1.Flex` (Always Free ARM64, 2 GB+)

Open inbound TCP `22` (admin CIDR), `80` (`0.0.0.0/0`), and `443` (`0.0.0.0/0`) in your VCN Security List or NSG (never `3306`), then launch:

```bash
oci compute instance launch \
  --compartment-id "<COMPARTMENT_OCID>" --availability-domain "<AD_NAME>" --subnet-id "<PUBLIC_SUBNET_OCID>" \
  --display-name "aya-school" --shape "VM.Standard.A1.Flex" \
  --shape-config '{"ocpus":1,"memoryInGBs":2}' \
  --image-id "<UBUNTU_24_04_ARM64_OCID>" --assign-public-ip true \
  --ssh-authorized-keys-file ~/.ssh/id_ed25519.pub \
  --user-data-file deploy/self-host/cloud-init.yaml
```

> **CRITICAL WARNING — OCI Ubuntu `iptables` `REJECT` trap:**
> Standard OCI Ubuntu images ship with a host `iptables` `REJECT` rule in the `INPUT` chain (persisted in `/etc/iptables/rules.v4`) that **blocks TCP `80` and `443` inside the VM** even when your OCI VCN Security List / NSG allows them.
>
> Immediately after SSHing into an OCI Ubuntu VM, allow ports `80` and `443` before the `REJECT` rule and persist:
>
> ```bash
> sudo iptables -I INPUT 6 -m state --state NEW -p tcp --dport 80 -j ACCEPT
> sudo iptables -I INPUT 6 -m state --state NEW -p tcp --dport 443 -j ACCEPT
> sudo netfilter-persistent save
> ```
>
> *(Run `sudo iptables -L INPUT -n --line-numbers` if needed to confirm the `ACCEPT` rules sit **above** the `REJECT` line.)*

---

## 5. DigitalOcean (`doctl`) — `s-1vcpu-2gb` (2 GB)

```bash
export DO_REGION="${DO_REGION:-blr1}"
export MY_SSH_CIDR="${MY_SSH_CIDR:-$(curl -fsS https://checkip.amazonaws.com)/32}"
DROPLET_ID=$(doctl compute droplet create aya-school --region "$DO_REGION" --image ubuntu-24-04-x64 \
  --size s-1vcpu-2gb --ssh-keys "<SSH_KEY_FINGERPRINT_OR_ID>" \
  --user-data-file deploy/self-host/cloud-init.yaml --wait --format ID --no-header)
doctl compute firewall create --name aya-school-fw --droplet-ids "$DROPLET_ID" \
  --inbound-rules "protocol:tcp,ports:22,address:${MY_SSH_CIDR} protocol:tcp,ports:80,address:0.0.0.0/0 protocol:tcp,ports:443,address:0.0.0.0/0" \
  --outbound-rules "protocol:tcp,ports:all,address:0.0.0.0/0 protocol:udp,ports:all,address:0.0.0.0/0 protocol:icmp,address:0.0.0.0/0"
```
