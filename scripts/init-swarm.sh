#!/bin/bash

echo "Initializing Docker Swarm on manager01..."
    
docker swarm init --advertise-addr 192.168.57.10
    
MANAGER_TOKEN=$(docker swarm join-token -q manager)
WORKER_TOKEN=$(docker swarm join-token -q worker)
    
echo "MANAGER_TOKEN=$MANAGER_TOKEN" > /vagrant/swarm-tokens.env
echo "WORKER_TOKEN=$WORKER_TOKEN" >> /vagrant/swarm-tokens.env
echo "SWARM_MANAGER_IP=192.168.57.10" >> /vagrant/swarm-tokens.env
    
echo "Swarm initialized on manager01"
echo "Manager Token: $MANAGER_TOKEN"
echo "Worker Token: $WORKER_TOKEN"
echo "Manager IP: 192.168.57.10"