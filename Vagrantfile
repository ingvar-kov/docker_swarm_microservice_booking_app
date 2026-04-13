Vagrant.configure("2") do |config|
  config.vm.box = "ubuntu/jammy64"

  config.vm.define "manager01" do |manager|
    manager.vm.hostname = "manager01"
    manager.vm.network "private_network", ip: "192.168.57.10"
    manager.vm.network "forwarded_port", guest: 3000, host: 3000
    manager.vm.network "forwarded_port", guest: 8081, host: 8081
    manager.vm.network "forwarded_port", guest: 8087, host: 8087
    manager.vm.network "forwarded_port", guest: 9090, host: 9090
    
    manager.vm.provider "virtualbox" do |vb|
      vb.memory = "5196"
      vb.cpus = 1
    end
    
    manager.vm.synced_folder ".", "/vagrant"
    manager.vm.provision "shell", path: "scripts/install-docker.sh"
    manager.vm.provision "shell", path: "scripts/init-swarm.sh"
  end

  config.vm.define "worker01" do |worker1|
    worker1.vm.hostname = "worker01"
    worker1.vm.network "private_network", ip: "192.168.57.11"
    
    worker1.vm.provider "virtualbox" do |vb|
      vb.memory = "3072"
      vb.cpus = 1
    end
    
    worker1.vm.provision "shell", path: "scripts/install-docker.sh"
    worker1.vm.provision "shell", path: "scripts/join-swarm.sh"
  end

  config.vm.define "worker02" do |worker2|
    worker2.vm.hostname = "worker02"
    worker2.vm.network "private_network", ip: "192.168.57.12"
    
    worker2.vm.provider "virtualbox" do |vb|
      vb.memory = "3072"
      vb.cpus = 1
    end
    
    worker2.vm.provision "shell", path: "scripts/install-docker.sh"
    worker2.vm.provision "shell", path: "scripts/join-swarm.sh"
  end
end
