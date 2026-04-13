#!/bin/bash

sleep 10

if [ -f /vagrant/swarm-tokens.env ]; then
    source /vagrant/swarm-tokens.env

    echo "Joining Docker Swarm as worker node: $(hostname)"
    
    docker swarm join \
        --token $WORKER_TOKEN \
        $SWARM_MANAGER_IP:2377
    
    echo "$(hostname) joined the swarm"
else
    echo "Error: swarm-tokens.env not found."
fi